
package com.br.tcc.traceability.apioperation.controller;

import com.br.tcc.traceability.apioperation.dto.ApiOperationResponse;
import com.br.tcc.traceability.apioperation.service.ApiOperationImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(
        "/api/v1/projects/{projectId}/snapshots/{snapshotId}/api-operations"
)
public class ApiOperationController {

    private final ApiOperationImportService importService;

    public ApiOperationController(
            ApiOperationImportService importService) {
        this.importService = importService;
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<ApiOperationResponse>> importOperations(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String yaml = new String(
                file.getBytes(),
                StandardCharsets.UTF_8
        );

        List<ApiOperationResponse> imported = importService.importYaml(
                projectId, snapshotId, yaml);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(imported);
    }

    @GetMapping
    public List<ApiOperationResponse> findAll(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId) {

        return importService.findAll(projectId, snapshotId);
    }
}
