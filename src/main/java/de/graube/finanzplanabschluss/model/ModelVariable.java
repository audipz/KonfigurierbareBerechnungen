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
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "model_variable")
public class ModelVariable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "model_version_id", nullable = false)
    private ModelVersion modelVersion;

    @Column(nullable = false, length = 100)
    private String code;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private VariableKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ValueType valueType = ValueType.DECIMAL;

    @Column(nullable = false)
    private boolean required = true;

    @Column(length = 2000)
    private String description;

    protected ModelVariable() {
    }

    public ModelVariable(ModelVersion modelVersion, String code, String name, VariableKind kind, ValueType valueType, boolean required, String description) {
        this.modelVersion = modelVersion;
        this.code = code;
        this.name = name;
        this.kind = kind;
        this.valueType = valueType;
        this.required = required;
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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public VariableKind getKind() {
        return kind;
    }

    public void setKind(VariableKind kind) {
        this.kind = kind;
    }

    public ValueType getValueType() {
        return valueType;
    }

    public void setValueType(ValueType valueType) {
        this.valueType = valueType;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

