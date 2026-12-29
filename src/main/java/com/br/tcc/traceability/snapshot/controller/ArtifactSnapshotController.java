
package com.br.tcc.traceability.snapshot.controller;

import com.br.tcc.traceability.snapshot.dto.CreateSnapshotRequest;
import com.br.tcc.traceability.snapshot.dto.SnapshotResponse;
import com.br.tcc.traceability.snapshot.service.ArtifactSnapshotService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/snapshots")
public class ArtifactSnapshotController {

    private final ArtifactSnapshotService snapshotService;

    public ArtifactSnapshotController(
            ArtifactSnapshotService snapshotService) {
        this.snapshotService = snapshotService;
    }

    @PostMapping
    public ResponseEntity<SnapshotResponse> create(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateSnapshotRequest request) {

        SnapshotResponse response =
                snapshotService.create(projectId, request);

        URI location = URI.create(
                "/api/v1/projects/" + projectId
                        + "/snapshots/" + response.id());

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<SnapshotResponse> findByProject(
            @PathVariable UUID projectId) {
        return snapshotService.findByProject(projectId);
    }
}
