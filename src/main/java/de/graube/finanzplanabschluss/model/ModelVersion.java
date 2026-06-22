package de.graube.finanzplanabschluss.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "model_version", uniqueConstraints = @UniqueConstraint(columnNames = {"model_id", "version_number"}))
public class ModelVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_id", nullable = false)
    private CalculationModel model;

    @Column(nullable = false)
    private Integer versionNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ModelStatus status = ModelStatus.DRAFT;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(mappedBy = "modelVersion")
    private List<ScenarioDefinition> scenarios = new ArrayList<>();

    @OneToMany(mappedBy = "modelVersion")
    private List<ModelVariable> variables = new ArrayList<>();

    @OneToMany(mappedBy = "modelVersion")
    private List<FormulaDefinition> formulas = new ArrayList<>();

    protected ModelVersion() {
    }

    public ModelVersion(CalculationModel model, Integer versionNumber, String notes) {
        this.model = model;
        this.versionNumber = versionNumber;
        this.notes = notes;
    }

    public UUID getId() {
        return id;
    }

    public CalculationModel getModel() {
        return model;
    }

    public void setModel(CalculationModel model) {
        this.model = model;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }

    public ModelStatus getStatus() {
        return status;
    }

    public void setStatus(ModelStatus status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ScenarioDefinition> getScenarios() {
        return scenarios;
    }

    public void setScenarios(List<ScenarioDefinition> scenarios) {
        this.scenarios = scenarios;
    }

    public List<ModelVariable> getVariables() {
        return variables;
    }

    public void setVariables(List<ModelVariable> variables) {
        this.variables = variables;
    }

    public List<FormulaDefinition> getFormulas() {
        return formulas;
    }

    public void setFormulas(List<FormulaDefinition> formulas) {
        this.formulas = formulas;
    }
}

