package de.graube.finanzplanabschluss.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "formula_definition")
public class FormulaDefinition {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_version_id", nullable = false)
    private ModelVersion modelVersion;

    @Column(length = 100)
    private String scenarioCode;

    @Column(nullable = false, length = 100)
    private String targetVariableCode;

    @Column(nullable = false, length = 4000)
    private String expression;

    @Column(nullable = false)
    private Integer sortOrder = 0;

    @Column(length = 2000)
    private String description;

    protected FormulaDefinition() {
    }

    public FormulaDefinition(ModelVersion modelVersion, String scenarioCode, String targetVariableCode, String expression, Integer sortOrder, String description) {
        this.modelVersion = modelVersion;
        this.scenarioCode = scenarioCode;
        this.targetVariableCode = targetVariableCode;
        this.expression = expression;
        this.sortOrder = sortOrder;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public ModelVersion getModelVersion() {
        return modelVersion;
    }

    public void setModelVersion(ModelVersion modelVersion) {
        this.modelVersion = modelVersion;
    }

    public String getScenarioCode() {
        return scenarioCode;
    }

    public void setScenarioCode(String scenarioCode) {
        this.scenarioCode = scenarioCode;
    }

    public String getTargetVariableCode() {
        return targetVariableCode;
    }

    public void setTargetVariableCode(String targetVariableCode) {
        this.targetVariableCode = targetVariableCode;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

