package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.CalculationRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CalculationRunRepository extends JpaRepository<CalculationRun, UUID> {
    List<CalculationRun> findByModelVersionIdOrderByStartedAtDesc(UUID modelVersionId);
}
