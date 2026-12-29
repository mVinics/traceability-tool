
package com.br.tcc.traceability.automatedtest.repository;

import com.br.tcc.traceability.automatedtest.entity.AutomatedTest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AutomatedTestRepository
        extends JpaRepository<AutomatedTest, UUID> {

    boolean existsBySnapshot_Id(UUID snapshotId);

    List<AutomatedTest> findBySnapshot_IdOrderByIdentifierAsc(
            UUID snapshotId);
}
