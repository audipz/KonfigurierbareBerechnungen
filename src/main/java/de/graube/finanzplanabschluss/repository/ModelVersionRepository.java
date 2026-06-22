package de.graube.finanzplanabschluss.repository;

import de.graube.finanzplanabschluss.model.ModelVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ModelVersionRepository extends JpaRepository<ModelVersion, UUID> {
    Optional<ModelVersion> findFirstByModelIdOrderByVersionNumberDesc(UUID modelId);

    Optional<ModelVersion> findByModelIdAndVersionNumber(UUID modelId, Integer versionNumber);

    List<ModelVersion> findByModelIdOrderByVersionNumberAsc(UUID modelId);
}
