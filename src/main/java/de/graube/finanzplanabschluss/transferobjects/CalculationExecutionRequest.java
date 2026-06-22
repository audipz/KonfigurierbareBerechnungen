package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record CalculationExecutionRequest(
        @NotBlank String tenantId,
        @NotBlank String scenarioCode,
        @NotNull Map<String, BigDecimal> inputValues
) {
}
