package de.graube.finanzplanabschluss.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import de.graube.finanzplanabschluss.exception.*;
import de.graube.finanzplanabschluss.model.*;
import de.graube.finanzplanabschluss.repository.*;
import de.graube.finanzplanabschluss.transferobjects.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class CalculationService {

    private final CalculationModelRepository modelRepository;
    private final ModelVersionRepository versionRepository;
    private final ScenarioDefinitionRepository scenarioRepository;
    private final ModelVariableRepository variableRepository;
    private final FormulaDefinitionRepository formulaRepository;
    private final CalculationRunRepository runRepository;
    private final CalculationResultRepository resultRepository;
    private FormulaEngine formulaEngine;
    private final ObjectMapper objectMapper;

    CalculationService(
            CalculationModelRepository modelRepository,
            ModelVersionRepository versionRepository,
            ScenarioDefinitionRepository scenarioRepository,
            ModelVariableRepository variableRepository,
            FormulaDefinitionRepository formulaRepository,
            CalculationRunRepository runRepository,
            CalculationResultRepository resultRepository,
            FormulaEngine formulaEngine,
            ObjectMapper objectMapper
    ) {
        this.modelRepository = modelRepository;
        this.versionRepository = versionRepository;
        this.scenarioRepository = scenarioRepository;
        this.variableRepository = variableRepository;
        this.formulaRepository = formulaRepository;
        this.runRepository = runRepository;
        this.resultRepository = resultRepository;
        this.formulaEngine = formulaEngine;
        this.objectMapper = objectMapper;
    }

    public List<ModelSummaryResponse> listModels(String tenantId) {
        return modelRepository.findAll().stream()
                .filter(model -> tenantId == null || tenantId.isBlank() || tenantId.equals(model.getTenantId()))
                .sorted(Comparator.comparing(CalculationModel::getName))
                .map(model -> new ModelSummaryResponse(
                        model.getId(),
                        model.getCode(),
                        model.getName(),
                        model.getTenantId(),
                        versionRepository.findByModelIdOrderByVersionNumberAsc(model.getId()).size()))
                .toList();
    }

    public CalculationModelDetailResponse getModel(UUID modelId) {
        CalculationModel model = findModel(modelId);
        List<ModelVersionResponse> versions = versionRepository.findByModelIdOrderByVersionNumberAsc(modelId).stream()
                .map(this::mapVersion)
                .toList();
        return new CalculationModelDetailResponse(model.getId(), model.getCode(), model.getName(), model.getDescription(), model.getTenantId(), versions);
    }

    public CalculationModelDetailResponse createModel(CalculationModelRequest request) {
        modelRepository.findByCodeAndTenantId(request.code(), request.tenantId())
                .ifPresent(model -> {
                    throw new CalculationException("Modellcode existiert bereits für diesen Mandanten: " + request.code());
                });

        CalculationModel model = new CalculationModel(request.code(), request.name(), request.description(), request.tenantId());
        model.setCreatedAt(Instant.now());
        model.setUpdatedAt(Instant.now());
        model = modelRepository.save(model);

        createVersion(model.getId(), request.initialVersion(), 1);
        return getModel(model.getId());
    }

    public CalculationModelDetailResponse updateModel(UUID modelId, CalculationModelUpdateRequest request) {
        CalculationModel model = findModel(modelId);
        model.setName(request.name());
        model.setDescription(request.description());
        model.setUpdatedAt(Instant.now());
        modelRepository.save(model);
        return getModel(modelId);
    }

    public ModelVersionResponse createVersion(UUID modelId, ModelVersionRequest request) {
        int nextVersionNumber = versionRepository.findFirstByModelIdOrderByVersionNumberDesc(modelId)
                .map(ModelVersion::getVersionNumber)
                .orElse(0) + 1;
        if (request == null) {
            ModelVersion sourceVersion = versionRepository.findFirstByModelIdOrderByVersionNumberDesc(modelId)
                    .orElseThrow(() -> new CalculationException("Für das Klonen wird mindestens eine vorhandene Version benötigt"));
            return cloneVersion(sourceVersion, nextVersionNumber);
        }
        return createVersion(modelId, request, nextVersionNumber);
    }

    public ValidationResponse validateModelVersion(UUID modelId, Integer versionNumber) {
        ModelVersion version = findVersion(modelId, versionNumber);
        List<String> errors = validateVersion(version);
        return new ValidationResponse(errors.isEmpty(), errors);
    }

    public CalculationRunResponse execute(UUID modelId, Integer versionNumber, CalculationExecutionRequest request) {
        CalculationModel model = findModel(modelId);
        if (!model.getTenantId().equals(request.tenantId())) {
            throw new CalculationException("Mandant passt nicht zum Modell");
        }
        ModelVersion version = findVersion(modelId, versionNumber);
        List<String> validationErrors = validateVersion(version);
        if (!validationErrors.isEmpty()) {
            throw new CalculationException("Modellversion ist nicht valide: " + String.join("; ", validationErrors));
        }

        Map<String, BigDecimal> values = new LinkedHashMap<>();
        request.inputValues().forEach(values::put);

        List<FormulaDefinition> selectedFormulas = selectFormulasForScenario(version, request.scenarioCode());
        Map<String, ParsedFormula> parsedByTarget = new HashMap<>();
        for (FormulaDefinition formula : selectedFormulas) {
            parsedByTarget.put(formula.getTargetVariableCode(), formulaEngine.parse(formula.getExpression()));
        }

        List<FormulaDefinition> ordered = topologicalOrder(selectedFormulas);
        CalculationRun run = new CalculationRun(version, request.scenarioCode(), request.tenantId(), toJson(request.inputValues()));
        run.setStartedAt(Instant.now());
        run.setStatus(RunStatus.PENDING);
        run = runRepository.save(run);

        try {
            List<CalculationResult> results = new ArrayList<>();
            for (FormulaDefinition formula : ordered) {
                ParsedFormula parsedFormula = parsedByTarget.get(formula.getTargetVariableCode());
                BigDecimal value = formulaEngine.evaluate(parsedFormula, values);
                values.put(formula.getTargetVariableCode(), value);
                results.add(new CalculationResult(run, formula.getTargetVariableCode(), value, value.toPlainString()));
            }
            resultRepository.saveAll(results);
            run.setStatus(RunStatus.SUCCESS);
            run.setFinishedAt(Instant.now());
            run.setMessage("Berechnung erfolgreich");
            runRepository.save(run);
            return new CalculationRunResponse(
                    run.getId(),
                    run.getStatus().name(),
                    run.getScenarioCode(),
                    results.stream()
                            .map(result -> new CalculationResultItemResponse(result.getVariableCode(), result.getNumericValue(), result.getTextualValue()))
                            .toList());
        } catch (RuntimeException ex) {
            run.setStatus(RunStatus.FAILED);
            run.setFinishedAt(Instant.now());
            run.setMessage(ex.getMessage());
            runRepository.save(run);
            throw ex;
        }
    }

    public CalculationRunResponse getRun(UUID runId) {
        CalculationRun run = runRepository.findById(runId)
                .orElseThrow(() -> new NotFoundException("Berechnungslauf nicht gefunden: " + runId));
        List<CalculationResultItemResponse> resultItems = resultRepository.findByCalculationRunId(runId).stream()
                .map(result -> new CalculationResultItemResponse(result.getVariableCode(), result.getNumericValue(), result.getTextualValue()))
                .toList();
        return new CalculationRunResponse(run.getId(), run.getStatus().name(), run.getScenarioCode(), resultItems);
    }

    public List<CalculationRunResponse> getRuns(UUID modelId, Integer versionNumber) {
        ModelVersion version = findVersion(modelId, versionNumber);
        return runRepository.findByModelVersionIdOrderByStartedAtDesc(version.getId()).stream()
                .map(run -> new CalculationRunResponse(
                        run.getId(),
                        run.getStatus().name(),
                        run.getScenarioCode(),
                        resultRepository.findByCalculationRunId(run.getId()).stream()
                                .map(result -> new CalculationResultItemResponse(result.getVariableCode(), result.getNumericValue(), result.getTextualValue()))
                                .toList()))
                .toList();
    }

    private ModelVersionResponse createVersion(UUID modelId, ModelVersionRequest request, int versionNumber) {
        CalculationModel model = findModel(modelId);
        ModelVersion version = new ModelVersion(model, versionNumber, request == null ? null : request.notes());
        version.setCreatedAt(Instant.now());
        version.setUpdatedAt(Instant.now());
        version = versionRepository.save(version);
        final ModelVersion versionRef = version;

        List<ScenarioDefinition> scenarios = request == null ? List.of() : request.scenarios().stream()
                .map(dto -> new ScenarioDefinition(versionRef, dto.code(), dto.name(), dto.description(), dto.active()))
                .toList();
        scenarioRepository.saveAll(scenarios);

        List<ModelVariable> variables = request == null ? List.of() : request.variables().stream()
                .map(dto -> new ModelVariable(versionRef, dto.code(), dto.name(), dto.kind(), dto.valueType(), dto.required(), dto.description()))
                .toList();
        variableRepository.saveAll(variables);

        List<FormulaDefinition> formulas = request == null ? List.of() : request.formulas().stream()
                .map(dto -> new FormulaDefinition(versionRef, normalizeScenarioCode(dto.scenarioCode()), dto.targetVariableCode(), dto.expression(), dto.sortOrder() == null ? 0 : dto.sortOrder(), dto.description()))
                .toList();
        formulaRepository.saveAll(formulas);

        version.setStatus(ModelStatus.DRAFT);
        version.setUpdatedAt(Instant.now());
        version = versionRepository.save(version);
        return mapVersion(version);
    }

    private ModelVersionResponse cloneVersion(ModelVersion sourceVersion, int newVersionNumber) {
        ModelVersion version = new ModelVersion(sourceVersion.getModel(), newVersionNumber, sourceVersion.getNotes());
        version.setCreatedAt(Instant.now());
        version.setUpdatedAt(Instant.now());
        version = versionRepository.save(version);
        final ModelVersion versionRef = version;

        List<ScenarioDefinition> scenarios = scenarioRepository.findByModelVersionId(sourceVersion.getId()).stream()
                .map(dto -> new ScenarioDefinition(versionRef, dto.getCode(), dto.getName(), dto.getDescription(), dto.isActive()))
                .toList();
        scenarioRepository.saveAll(scenarios);

        List<ModelVariable> variables = variableRepository.findByModelVersionId(sourceVersion.getId()).stream()
                .map(dto -> new ModelVariable(versionRef, dto.getCode(), dto.getName(), dto.getKind(), dto.getValueType(), dto.isRequired(), dto.getDescription()))
                .toList();
        variableRepository.saveAll(variables);

        List<FormulaDefinition> formulas = formulaRepository.findByModelVersionId(sourceVersion.getId()).stream()
                .map(dto -> new FormulaDefinition(versionRef, dto.getScenarioCode(), dto.getTargetVariableCode(), dto.getExpression(), dto.getSortOrder(), dto.getDescription()))
                .toList();
        formulaRepository.saveAll(formulas);

        version.setStatus(ModelStatus.DRAFT);
        version.setUpdatedAt(Instant.now());
        version = versionRepository.save(version);
        return mapVersion(version);
    }

    private ModelVersion findVersion(UUID modelId, Integer versionNumber) {
        return versionRepository.findByModelIdAndVersionNumber(modelId, versionNumber)
                .orElseThrow(() -> new NotFoundException("Modellversion nicht gefunden: " + modelId + " / " + versionNumber));
    }

    private CalculationModel findModel(UUID modelId) {
        return modelRepository.findById(modelId)
                .orElseThrow(() -> new NotFoundException("Modell nicht gefunden: " + modelId));
    }

    private ModelVersionResponse mapVersion(ModelVersion version) {
        List<ScenarioResponse> scenarios = scenarioRepository.findByModelVersionId(version.getId()).stream()
                .sorted(Comparator.comparing(ScenarioDefinition::getCode))
                .map(item -> new ScenarioResponse(item.getCode(), item.getName(), item.getDescription(), item.isActive()))
                .toList();
        List<VariableResponse> variables = variableRepository.findByModelVersionId(version.getId()).stream()
                .sorted(Comparator.comparing(ModelVariable::getCode))
                .map(item -> new VariableResponse(item.getCode(), item.getName(), item.getKind(), item.getValueType(), item.isRequired(), item.getDescription()))
                .toList();
        List<FormulaResponse> formulas = formulaRepository.findByModelVersionId(version.getId()).stream()
                .sorted(Comparator.comparing(FormulaDefinition::getSortOrder).thenComparing(FormulaDefinition::getTargetVariableCode))
                .map(item -> new FormulaResponse(item.getScenarioCode(), item.getTargetVariableCode(), item.getExpression(), item.getSortOrder(), item.getDescription()))
                .toList();
        return new ModelVersionResponse(version.getId(), version.getVersionNumber(), version.getStatus(), version.getNotes(), scenarios, variables, formulas);
    }

    private List<String> validateVersion(ModelVersion version) {
        List<String> errors = new ArrayList<>();
        List<ModelVariable> variables = variableRepository.findByModelVersionId(version.getId());
        List<FormulaDefinition> formulas = formulaRepository.findByModelVersionId(version.getId());

        Set<String> variableCodes = variables.stream().map(ModelVariable::getCode).collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> formulaTargets = formulas.stream().map(FormulaDefinition::getTargetVariableCode).collect(Collectors.toCollection(LinkedHashSet::new));
        Set<String> allAvailableNames = new HashSet<>(variableCodes);
        allAvailableNames.addAll(formulaTargets);

        for (FormulaDefinition formula : formulas) {
            try {
                ParsedFormula parsed = formulaEngine.parse(formula.getExpression());
                for (String dependency : parsed.dependencies()) {
                    if (!allAvailableNames.contains(dependency)) {
                        errors.add("Unbekannte Variable in Formel " + formula.getTargetVariableCode() + ": " + dependency);
                    }
                }
            } catch (RuntimeException ex) {
                errors.add("Ungültige Formel für " + formula.getTargetVariableCode() + ": " + ex.getMessage());
            }
        }

        for (ScenarioDefinition scenario : scenarioRepository.findByModelVersionId(version.getId())) {
            errors.addAll(validateScenario(version, scenario.getCode(), variables, formulas));
        }

        if (scenarioRepository.findByModelVersionId(version.getId()).isEmpty()) {
            errors.addAll(validateScenario(version, null, variables, formulas));
        }

        return errors;
    }

    private List<String> validateScenario(ModelVersion version, String scenarioCode, List<ModelVariable> variables, List<FormulaDefinition> formulas) {
        List<String> errors = new ArrayList<>();
        List<FormulaDefinition> applicable = formulas.stream()
                .filter(formula -> formula.getScenarioCode() == null || Objects.equals(formula.getScenarioCode(), scenarioCode))
                .toList();

        Map<String, Long> scopedCounts = applicable.stream()
                .collect(Collectors.groupingBy(
                        formula -> (formula.getScenarioCode() == null ? "DEFAULT" : formula.getScenarioCode()) + "|" + formula.getTargetVariableCode(),
                        Collectors.counting()));

        for (Map.Entry<String, Long> entry : scopedCounts.entrySet()) {
            if (entry.getValue() > 1) {
                errors.add("Mehrere Formeln im selben Scope für " + entry.getKey().split("\\|", 2)[1] + " im Szenario " + scenarioLabel(scenarioCode));
            }
        }

        List<FormulaDefinition> selected = selectFormulasForScenario(formulas, scenarioCode);
        Map<String, FormulaDefinition> byTarget = new LinkedHashMap<>();
        for (FormulaDefinition formula : selected) {
            FormulaDefinition existing = byTarget.putIfAbsent(formula.getTargetVariableCode(), formula);
            if (existing != null) {
                errors.add("Mehrere Formeln für Zielvariable " + formula.getTargetVariableCode() + " im Szenario " + scenarioLabel(scenarioCode));
            }
        }

        Set<String> allowedNames = new HashSet<>(variables.stream().map(ModelVariable::getCode).toList());
        allowedNames.addAll(byTarget.keySet());

        for (FormulaDefinition formula : selected) {
            try {
                ParsedFormula parsed = formulaEngine.parse(formula.getExpression());
                for (String dependency : parsed.dependencies()) {
                    if (!allowedNames.contains(dependency)) {
                        errors.add("Fehlende Variable " + dependency + " in Szenario " + scenarioLabel(scenarioCode) + " für Zielvariable " + formula.getTargetVariableCode());
                    }
                }
            } catch (RuntimeException ex) {
                errors.add("Fehler in Formel " + formula.getTargetVariableCode() + " (Szenario " + scenarioLabel(scenarioCode) + "): " + ex.getMessage());
            }
        }

        try {
            topologicalOrder(selected);
        } catch (RuntimeException ex) {
            errors.add("Zyklische Abhängigkeit im Szenario " + scenarioLabel(scenarioCode) + ": " + ex.getMessage());
        }

        return errors;
    }

    private List<FormulaDefinition> topologicalOrder(List<FormulaDefinition> formulas) {
        Map<String, FormulaDefinition> byTarget = formulas.stream()
                .collect(Collectors.toMap(FormulaDefinition::getTargetVariableCode, formula -> formula, (left, right) -> left, LinkedHashMap::new));

        Map<String, Set<String>> dependencies = new LinkedHashMap<>();
        Map<String, Integer> indegree = new LinkedHashMap<>();
        for (FormulaDefinition formula : formulas) {
            ParsedFormula parsed = formulaEngine.parse(formula.getExpression());
            Set<String> deps = parsed.dependencies().stream()
                    .filter(byTarget::containsKey)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            dependencies.put(formula.getTargetVariableCode(), deps);
            indegree.putIfAbsent(formula.getTargetVariableCode(), 0);
        }
        for (Map.Entry<String, Set<String>> entry : dependencies.entrySet()) {
            for (String dependency : entry.getValue()) {
                indegree.put(entry.getKey(), indegree.get(entry.getKey()) + 1);
            }
        }

        ArrayDeque<String> queue = new ArrayDeque<>();
        indegree.entrySet().stream()
                .filter(entry -> entry.getValue() == 0)
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> queue.add(entry.getKey()));

        List<String> orderedTargets = new ArrayList<>();
        while (!queue.isEmpty()) {
            String target = queue.removeFirst();
            orderedTargets.add(target);
            for (Map.Entry<String, Set<String>> entry : dependencies.entrySet()) {
                if (entry.getValue().contains(target)) {
                    indegree.put(entry.getKey(), indegree.get(entry.getKey()) - 1);
                    if (indegree.get(entry.getKey()) == 0) {
                        queue.add(entry.getKey());
                    }
                }
            }
        }

        if (orderedTargets.size() != formulas.size()) {
            throw new CalculationException("Zyklus erkannt");
        }

        List<FormulaDefinition> ordered = new ArrayList<>();
        for (String target : orderedTargets) {
            ordered.add(byTarget.get(target));
        }
        return ordered;
    }

    private List<FormulaDefinition> selectFormulasForScenario(ModelVersion version, String scenarioCode) {
        return selectFormulasForScenario(formulaRepository.findByModelVersionId(version.getId()), scenarioCode);
    }

    private List<FormulaDefinition> selectFormulasForScenario(List<FormulaDefinition> formulas, String scenarioCode) {
        Map<String, FormulaDefinition> selected = new LinkedHashMap<>();
        for (FormulaDefinition formula : formulas.stream()
                .filter(item -> item.getScenarioCode() == null)
                .sorted(Comparator.comparing(FormulaDefinition::getSortOrder).thenComparing(FormulaDefinition::getTargetVariableCode))
                .toList()) {
            selected.put(formula.getTargetVariableCode(), formula);
        }
        if (scenarioCode != null) {
            for (FormulaDefinition formula : formulas.stream()
                    .filter(item -> scenarioCode.equals(item.getScenarioCode()))
                    .sorted(Comparator.comparing(FormulaDefinition::getSortOrder).thenComparing(FormulaDefinition::getTargetVariableCode))
                    .toList()) {
                selected.put(formula.getTargetVariableCode(), formula);
            }
        }
        return new ArrayList<>(selected.values());
    }

    private String normalizeScenarioCode(String scenarioCode) {
        return scenarioCode == null || scenarioCode.isBlank() ? null : scenarioCode.trim();
    }

    private String scenarioLabel(String scenarioCode) {
        return scenarioCode == null ? "DEFAULT" : scenarioCode;
    }

    private String toJson(Map<String, BigDecimal> inputValues) {
        try {
            return objectMapper.writeValueAsString(inputValues);
        } catch (JsonProcessingException ex) {
            throw new CalculationException("Eingabewerte konnten nicht serialisiert werden", ex);
        }
    }
}

