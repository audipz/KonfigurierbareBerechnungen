package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CalculationModelRequest(
        @NotBlank String code,
        @NotBlank String name,
        String description,
        @NotBlank String tenantId,
        @NotNull ModelVersionRequest initialVersion
) {
}
