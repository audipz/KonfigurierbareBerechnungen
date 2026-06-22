package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.CalculationModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CalculationModelRepository extends JpaRepository<CalculationModel, UUID> {
    Optional<CalculationModel> findByCodeAndTenantId(String code, String tenantId);
}
