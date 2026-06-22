package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.FormulaDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FormulaDefinitionRepository extends JpaRepository<FormulaDefinition, UUID> {
    List<FormulaDefinition> findByModelVersionId(UUID modelVersionId);
}
