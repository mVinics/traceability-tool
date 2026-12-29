
package com.br.tcc.traceability.apioperation.service;

import com.br.tcc.traceability.apioperation.dto.ApiOperationResponse;
import com.br.tcc.traceability.apioperation.entity.ApiOperation;
import com.br.tcc.traceability.apioperation.repository.ApiOperationRepository;
import com.br.tcc.traceability.importation.parser.OpenApiOperationParser;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import com.br.tcc.traceability.snapshot.repository.ArtifactSnapshotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class ApiOperationImportService {

    private final OpenApiOperationParser parser;
    private final ApiOperationRepository operationRepository;
    private final ArtifactSnapshotRepository snapshotRepository;

    public ApiOperationImportService(
            OpenApiOperationParser parser,
            ApiOperationRepository operationRepository,
            ArtifactSnapshotRepository snapshotRepository) {
        this.parser = parser;
        this.operationRepository = operationRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional
    public List<ApiOperationResponse> importYaml(
            UUID projectId, UUID snapshotId, String yaml) {

        ArtifactSnapshot snapshot = findSnapshot(
                projectId, snapshotId);

        if (operationRepository.existsBySnapshot_Id(snapshotId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "API operations already imported for this snapshot");
        }

        var parsed = parseYaml(yaml);

        List<ApiOperation> operations = parsed.stream()
                .map(item -> new ApiOperation(snapshot, item))
                .toList();

        return operationRepository.saveAll(operations)
                .stream()
                .map(ApiOperationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ApiOperationResponse> findAll(
            UUID projectId, UUID snapshotId) {

        findSnapshot(projectId, snapshotId);

        return operationRepository
                .findBySnapshot_IdOrderByOperationIdAsc(snapshotId)
                .stream()
                .map(ApiOperationResponse::from)
                .toList();
    }

    private List<com.br.tcc.traceability.importation.dto.ParsedApiOperation>
    parseYaml(String yaml) {
        try {
            return parser.parse(yaml);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage(),
                    exception);
        }
    }

    private ArtifactSnapshot findSnapshot(
            UUID projectId, UUID snapshotId) {

        ArtifactSnapshot snapshot = snapshotRepository
                .findById(snapshotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Snapshot not found"));

        if (!snapshot.getProject().getId().equals(projectId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Snapshot does not belong to the project");
        }

        return snapshot;
    }
}
