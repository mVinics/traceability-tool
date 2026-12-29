
package com.br.tcc.traceability.automatedtest.controller;

import com.br.tcc.traceability.automatedtest.dto.AutomatedTestResponse;
import com.br.tcc.traceability.automatedtest.service.AutomatedTestImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        "/api/v1/projects/{projectId}/snapshots/{snapshotId}/automated-tests"
)
public class AutomatedTestController {

    private final AutomatedTestImportService importService;

    public AutomatedTestController(
            AutomatedTestImportService importService) {
        this.importService = importService;
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<AutomatedTestResponse>> importTests(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<AutomatedTestResponse> imported;

        try (var input = file.getInputStream()) {
            imported = importService.importZip(
                    projectId, snapshotId, input);
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(imported);
    }

    @GetMapping
    public List<AutomatedTestResponse> findAll(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId) {

        return importService.findAll(projectId, snapshotId);
    }
}
