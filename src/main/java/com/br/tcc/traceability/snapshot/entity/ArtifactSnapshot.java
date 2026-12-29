
package com.br.tcc.traceability.snapshot.entity;

import com.br.tcc.traceability.project.entity.Project;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Entity
@Table(
        name = "artifact_snapshots",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_project_version",
                columnNames = {"project_id", "version_label"}
        )
)
public class ArtifactSnapshot {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "version_label", nullable = false, length = 50)
    private String versionLabel;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected ArtifactSnapshot() {
    }

    public ArtifactSnapshot(Project project, String versionLabel) {
        this.id = UUID.randomUUID();
        this.project = project;
        this.versionLabel = versionLabel;
        this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public UUID getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public String getVersionLabel() {
        return versionLabel;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
