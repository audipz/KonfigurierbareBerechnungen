package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotBlank;

public record CalculationModelUpdateRequest(
        @NotBlank String name,
        String description
) {
}
