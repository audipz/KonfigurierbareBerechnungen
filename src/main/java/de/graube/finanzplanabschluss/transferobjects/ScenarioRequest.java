package de.graube.finanzplanabschluss.transferobjects;

import jakarta.validation.constraints.NotBlank;

public record ScenarioRequest(
        @NotBlank String code,
        @NotBlank String name,
        String description,
        boolean active
) {
}
