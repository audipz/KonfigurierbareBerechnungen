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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "calculation_run")
public class CalculationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_version_id", nullable = false)
    private ModelVersion modelVersion;

    @Column(nullable = false, length = 100)
    private String scenarioCode;

    @Column(nullable = false, length = 100)
    private String tenantId;

    @Column(nullable = false, length = 2000)
    private String inputValuesJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RunStatus status = RunStatus.PENDING;

    @Column(nullable = false)
    private Instant startedAt;

    @Column
    private Instant finishedAt;

    @Column(length = 4000)
    private String message;

    @OneToMany(mappedBy = "calculationRun")
    private List<CalculationResult> results = new ArrayList<>();

    protected CalculationRun() {
    }

    public CalculationRun(ModelVersion modelVersion, String scenarioCode, String tenantId, String inputValuesJson) {
        this.modelVersion = modelVersion;
        this.scenarioCode = scenarioCode;
        this.tenantId = tenantId;
        this.inputValuesJson = inputValuesJson;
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

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public String getInputValuesJson() {
        return inputValuesJson;
    }

    public void setInputValuesJson(String inputValuesJson) {
        this.inputValuesJson = inputValuesJson;
    }

    public RunStatus getStatus() {
        return status;
    }

    public void setStatus(RunStatus status) {
        this.status = status;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(Instant finishedAt) {
        this.finishedAt = finishedAt;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<CalculationResult> getResults() {
        return results;
    }

    public void setResults(List<CalculationResult> results) {
        this.results = results;
    }
}

