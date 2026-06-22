package de.graube.finanzplanabschluss.services;

import java.util.Set;

public record ParsedFormula(String expression, FormulaNode root, Set<String> dependencies) {
}
