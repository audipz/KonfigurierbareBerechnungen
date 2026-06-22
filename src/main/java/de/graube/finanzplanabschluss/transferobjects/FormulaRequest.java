package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotBlank;

public record FormulaRequest(
        String scenarioCode,
        @NotBlank String targetVariableCode,
        @NotBlank String expression,
        Integer sortOrder,
        String description
) {
}
