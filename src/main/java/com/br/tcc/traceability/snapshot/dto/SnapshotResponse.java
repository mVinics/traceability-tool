
package com.br.tcc.traceability.snapshot.dto;

import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SnapshotResponse(
        UUID id,
        UUID projectId,
        String versionLabel,
        OffsetDateTime createdAt
) {
    public static SnapshotResponse from(ArtifactSnapshot snapshot) {
        return new SnapshotResponse(
                snapshot.getId(),
                snapshot.getProject().getId(),
                snapshot.getVersionLabel(),
                snapshot.getCreatedAt()
        );
    }
}
