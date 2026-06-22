package de.graube.finanzplanabschluss;

import de.graube.finanzplanabschluss.exception.CalculationException;
import de.graube.finanzplanabschluss.services.DefaultFormulaEngine;
import de.graube.finanzplanabschluss.services.FormulaEngine;
import de.graube.finanzplanabschluss.services.ParsedFormula;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormulaEngineTest {

    private FormulaEngine formulaEngine;

    @BeforeEach
    void setUp() {
        formulaEngine = new DefaultFormulaEngine();
    }

    @Test
    void evaluatesArithmeticExpressions() {
        ParsedFormula formula = formulaEngine.parse("2 + 3 * 4");

        BigDecimal result = formulaEngine.evaluate(formula, Map.of());

        assertEquals(0, result.compareTo(new BigDecimal("14")));
    }

    @Test
    void evaluatesVariablesAndFunctions() {
        ParsedFormula formula = formulaEngine.parse("round((A + B) / C, 2)");

        BigDecimal result = formulaEngine.evaluate(formula, Map.of(
                "A", new BigDecimal("10"),
                "B", new BigDecimal("5"),
                "C", new BigDecimal("4")
        ));

        assertEquals(0, result.compareTo(new BigDecimal("3.75")));
    }

    @Test
    void throwsOnDivisionByZero() {
        ParsedFormula formula = formulaEngine.parse("A / B");

        assertThrows(CalculationException.class, () -> formulaEngine.evaluate(formula, Map.of(
                "A", new BigDecimal("10"),
                "B", BigDecimal.ZERO
        )));
    }

    @Test
    void throwsOnMissingVariable() {
        ParsedFormula formula = formulaEngine.parse("A + B");

        assertThrows(CalculationException.class, () -> formulaEngine.evaluate(formula, Map.of(
                "A", new BigDecimal("10")
        )));
    }
}

