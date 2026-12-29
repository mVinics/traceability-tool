
package com.br.tcc.traceability.apioperation.repository;

import com.br.tcc.traceability.apioperation.entity.ApiOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApiOperationRepository
        extends JpaRepository<ApiOperation, UUID> {

    boolean existsBySnapshot_Id(UUID snapshotId);

    List<ApiOperation> findBySnapshot_IdOrderByOperationIdAsc(
            UUID snapshotId);
}
