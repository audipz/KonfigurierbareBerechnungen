package de.graube.finanzplanabschluss.controller;

import de.graube.finanzplanabschluss.services.CalculationService;
import de.graube.finanzplanabschluss.transferobjects.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/models")
@CrossOrigin(origins = "http://localhost:4200")
class CalculationModelController {

    private final CalculationService calculationService;

    CalculationModelController(CalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @GetMapping
    List<ModelSummaryResponse> listModels(@RequestParam(required = false) String tenantId) {
        return calculationService.listModels(tenantId);
    }

    @PostMapping
    ResponseEntity<CalculationModelDetailResponse> createModel(@Valid @RequestBody CalculationModelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(calculationService.createModel(request));
    }

    @GetMapping("/{modelId}")
    CalculationModelDetailResponse getModel(@PathVariable UUID modelId) {
        return calculationService.getModel(modelId);
    }

    @PutMapping("/{modelId}")
    CalculationModelDetailResponse updateModel(@PathVariable UUID modelId, @Valid @RequestBody CalculationModelUpdateRequest request) {
        return calculationService.updateModel(modelId, request);
    }

    @PostMapping("/{modelId}/versions")
    ResponseEntity<ModelVersionResponse> createVersion(
            @PathVariable UUID modelId,
            @RequestBody(required = false) ModelVersionRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(calculationService.createVersion(modelId, request));
    }

    @PostMapping("/{modelId}/versions/{versionNumber}/validate")
    ValidationResponse validateVersion(@PathVariable UUID modelId, @PathVariable Integer versionNumber) {
        return calculationService.validateModelVersion(modelId, versionNumber);
    }

    @PostMapping("/{modelId}/versions/{versionNumber}/execute")
    CalculationRunResponse execute(
            @PathVariable UUID modelId,
            @PathVariable Integer versionNumber,
            @Valid @RequestBody CalculationExecutionRequest request
    ) {
        return calculationService.execute(modelId, versionNumber, request);
    }

    @GetMapping("/{modelId}/versions/{versionNumber}/runs")
    List<CalculationRunResponse> listRuns(@PathVariable UUID modelId, @PathVariable Integer versionNumber) {
        return calculationService.getRuns(modelId, versionNumber);
    }
}

