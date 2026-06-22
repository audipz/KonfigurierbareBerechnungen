package de.graube.finanzplanabschluss.transferobjects;

import de.graube.finanzplanabschluss.model.ValueType;
import de.graube.finanzplanabschluss.model.VariableKind;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record VariableRequest(
        @NotBlank String code,
        @NotBlank String name,
        @NotNull VariableKind kind,
        @NotNull ValueType valueType,
        boolean required,
        String description
) {
}
