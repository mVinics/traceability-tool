
package com.br.tcc.traceability.snapshot.repository;

import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ArtifactSnapshotRepository extends JpaRepository<ArtifactSnapshot, UUID> {
    List<ArtifactSnapshot> findByProject_IdOrderByCreatedAtAsc(UUID projectId);
}
