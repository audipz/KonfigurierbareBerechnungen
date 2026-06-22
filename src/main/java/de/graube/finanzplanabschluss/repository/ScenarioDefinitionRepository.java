package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.ScenarioDefinition;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ScenarioDefinitionRepository extends JpaRepository<ScenarioDefinition, UUID> {
    List<ScenarioDefinition> findByModelVersionId(UUID modelVersionId);
}

