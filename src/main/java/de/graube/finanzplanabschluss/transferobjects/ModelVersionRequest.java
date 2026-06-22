package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record ModelVersionRequest(
        String notes,
        @NotEmpty List<ScenarioRequest> scenarios,
        @NotEmpty List<VariableRequest> variables,
        @NotEmpty List<FormulaRequest> formulas
) {
}
