package de.graube.finanzplanabschluss.transferobjects;

import de.graube.finanzplanabschluss.model.ModelStatus;

import java.util.List;
import java.util.UUID;

public record ModelVersionResponse(
        UUID id,
        Integer versionNumber,
        ModelStatus status,
        String notes,
        List<ScenarioResponse> scenarios,
        List<VariableResponse> variables,
        List<FormulaResponse> formulas
) {
}
