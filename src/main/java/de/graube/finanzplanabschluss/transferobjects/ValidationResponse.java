package de.graube.finanzplanabschluss.transferobjects;

import java.util.List;

public record ValidationResponse(boolean valid, List<String> errors) {
}

