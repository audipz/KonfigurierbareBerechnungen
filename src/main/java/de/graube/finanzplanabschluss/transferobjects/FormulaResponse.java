package de.graube.finanzplanabschluss.transferobjects;

public record FormulaResponse(String scenarioCode, String targetVariableCode, String expression, Integer sortOrder,
                              String description) {
}
