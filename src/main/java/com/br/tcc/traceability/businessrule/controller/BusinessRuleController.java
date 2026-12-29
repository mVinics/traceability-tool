
package com.br.tcc.traceability.businessrule.controller;

import com.br.tcc.traceability.businessrule.dto.BusinessRuleResponse;
import com.br.tcc.traceability.businessrule.service.BusinessRuleImportService;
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
        "/api/v1/projects/{projectId}/snapshots/{snapshotId}/business-rules"
)
public class BusinessRuleController {

    private final BusinessRuleImportService importService;

    public BusinessRuleController(
            BusinessRuleImportService importService) {
        this.importService = importService;
    }

    @PostMapping(
            value = "/import",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<List<BusinessRuleResponse>> importRules(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId,
            @RequestParam("file") MultipartFile file)
            throws IOException {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        String markdown = new String(
                file.getBytes(),
                StandardCharsets.UTF_8
        );

        List<BusinessRuleResponse> imported =
                importService.importMarkdown(
                        projectId, snapshotId, markdown);

        return ResponseEntity.status(201).body(imported);
    }

    @GetMapping
    public List<BusinessRuleResponse> findAll(
            @PathVariable UUID projectId,
            @PathVariable UUID snapshotId) {

        return importService.findAll(projectId, snapshotId);
    }
}
