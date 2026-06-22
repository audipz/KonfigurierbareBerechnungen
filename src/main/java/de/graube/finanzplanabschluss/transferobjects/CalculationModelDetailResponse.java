package de.graube.finanzplanabschluss.transferobjects;

import java.util.List;
import java.util.UUID;

public record CalculationModelDetailResponse(
        UUID id,
        String code,
        String name,
        String description,
        String tenantId,
        List<ModelVersionResponse> versions
) {
}
