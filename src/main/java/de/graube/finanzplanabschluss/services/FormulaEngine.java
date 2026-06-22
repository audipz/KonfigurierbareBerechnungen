package de.graube.finanzplanabschluss.services;


import java.math.BigDecimal;
import java.util.Map;

public interface FormulaEngine {

    ParsedFormula parse(String expression);

    BigDecimal evaluate(ParsedFormula formula, Map<String, BigDecimal> variables);
}

