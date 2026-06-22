package de.graube.finanzplanabschluss.transferobjects;

import de.graube.finanzplanabschluss.model.ValueType;
import de.graube.finanzplanabschluss.model.VariableKind;

public record VariableResponse(String code, String name, VariableKind kind, ValueType valueType, boolean required,
                               String description) {
}
