package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.ModelVariable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ModelVariableRepository extends JpaRepository<ModelVariable, UUID> {
    List<ModelVariable> findByModelVersionId(UUID modelVersionId);
}
