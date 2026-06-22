package de.graube.finanzplanabschluss.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "calculation_result")
public class CalculationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "calculation_run_id", nullable = false)
    private CalculationRun calculationRun;

    @Column(nullable = false, length = 100)
    private String variableCode;

    @Column(precision = 19, scale = 6)
    private BigDecimal numericValue;

    @Column(length = 2000)
    private String textualValue;

    protected CalculationResult() {
    }

    public CalculationResult(CalculationRun calculationRun, String variableCode, BigDecimal numericValue, String textualValue) {
        this.calculationRun = calculationRun;
        this.variableCode = variableCode;
        this.numericValue = numericValue;
        this.textualValue = textualValue;
    }

    public UUID getId() {
        return id;
    }

    public CalculationRun getCalculationRun() {
        return calculationRun;
    }

    public void setCalculationRun(CalculationRun calculationRun) {
        this.calculationRun = calculationRun;
    }

    public String getVariableCode() {
        return variableCode;
    }

    public void setVariableCode(String variableCode) {
        this.variableCode = variableCode;
    }

    public BigDecimal getNumericValue() {
        return numericValue;
    }

    public void setNumericValue(BigDecimal numericValue) {
        this.numericValue = numericValue;
    }

    public String getTextualValue() {
        return textualValue;
    }

    public void setTextualValue(String textualValue) {
        this.textualValue = textualValue;
    }
}

