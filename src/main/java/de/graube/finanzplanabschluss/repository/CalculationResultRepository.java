package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.CalculationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CalculationResultRepository extends JpaRepository<CalculationResult, UUID> {
    List<CalculationResult> findByCalculationRunId(UUID runId);
}
