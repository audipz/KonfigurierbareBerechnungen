package de.graube.finanzplanabschluss.transferobjects;

import java.math.BigDecimal;

public record CalculationResultItemResponse(String variableCode, BigDecimal numericValue, String textualValue) {
}
