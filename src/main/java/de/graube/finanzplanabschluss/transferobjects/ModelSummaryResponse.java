package de.graube.finanzplanabschluss.transferobjects;

import java.util.UUID;

public record ModelSummaryResponse(UUID id, String code, String name, String tenantId, int versionCount) {
}
