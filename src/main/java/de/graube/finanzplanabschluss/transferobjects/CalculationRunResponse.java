package de.graube.finanzplanabschluss.transferobjects;

import java.util.List;
import java.util.UUID;

public record CalculationRunResponse(UUID runId, String status, String scenarioCode,
                                     List<CalculationResultItemResponse> results) {
}
