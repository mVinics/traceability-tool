
package com.br.tcc.traceability.apioperation.entity;

import com.br.tcc.traceability.importation.dto.ParsedApiOperation;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "api_operations")
public class ApiOperation {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "snapshot_id", nullable = false)
    private ArtifactSnapshot snapshot;

    @Column(name = "operation_id", nullable = false, length = 255)
    private String operationId;

    @Column(name = "http_method", nullable = false, length = 10)
    private String httpMethod;

    @Column(nullable = false, length = 500)
    private String path;

    @Column(columnDefinition = "text")
    private String summary;

    protected ApiOperation() {
    }

    public ApiOperation(
            ArtifactSnapshot snapshot,
            ParsedApiOperation parsed) {

        this.id = UUID.randomUUID();
        this.snapshot = snapshot;
        this.operationId = parsed.operationId();
        this.httpMethod = parsed.httpMethod();
        this.path = parsed.path();
        this.summary = parsed.summary();
    }

    public UUID getId() {
        return id;
    }

    public ArtifactSnapshot getSnapshot() {
        return snapshot;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getHttpMethod() {
        return httpMethod;
    }

    public String getPath() {
        return path;
    }

    public String getSummary() {
        return summary;
    }
}
