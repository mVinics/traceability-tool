
package com.br.tcc.traceability.snapshot.service;

import com.br.tcc.traceability.project.entity.Project;
import com.br.tcc.traceability.project.repository.ProjectRepository;
import com.br.tcc.traceability.snapshot.dto.CreateSnapshotRequest;
import com.br.tcc.traceability.snapshot.dto.SnapshotResponse;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import com.br.tcc.traceability.snapshot.repository.ArtifactSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ArtifactSnapshotService {

    private final ArtifactSnapshotRepository snapshotRepository;
    private final ProjectRepository projectRepository;

    public ArtifactSnapshotService(
            ArtifactSnapshotRepository snapshotRepository,
            ProjectRepository projectRepository) {
        this.snapshotRepository = snapshotRepository;
        this.projectRepository = projectRepository;
    }

    @Transactional
    public SnapshotResponse create(
            UUID projectId,
            CreateSnapshotRequest request) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Project not found"));

        String versionLabel = request.versionLabel().trim();

        if (versionLabel.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Version label must not be blank");
        }

        ArtifactSnapshot snapshot =
                new ArtifactSnapshot(project, versionLabel);

        return SnapshotResponse.from(snapshotRepository.save(snapshot));
    }

    @Transactional(readOnly = true)
    public List<SnapshotResponse> findByProject(UUID projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Project not found");
        }

        return snapshotRepository.findByProject_IdOrderByCreatedAtAsc(projectId)
                .stream()
                .map(SnapshotResponse::from)
                .toList();
    }
}
