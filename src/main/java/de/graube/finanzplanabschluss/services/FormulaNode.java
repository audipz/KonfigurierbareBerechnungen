package de.graube.finanzplanabschluss.services;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

public interface FormulaNode {

    BigDecimal evaluate(Map<String, BigDecimal> variables);

    Set<String> dependencies();
}
