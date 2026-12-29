
package com.br.tcc.traceability.automatedtest.entity;

import com.br.tcc.traceability.importation.dto.ParsedAutomatedTest;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "automated_tests")
public class AutomatedTest {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "snapshot_id", nullable = false)
    private ArtifactSnapshot snapshot;

    @Column(nullable = false, length = 500)
    private String identifier;

    @Column(name = "class_name", nullable = false, length = 400)
    private String className;

    @Column(name = "method_name", nullable = false, length = 255)
    private String methodName;

    @Column(nullable = false, length = 80)
    private String annotation;

    @Column(name = "source_path", nullable = false, length = 1000)
    private String sourcePath;

    protected AutomatedTest() {
    }

    public AutomatedTest(
            ArtifactSnapshot snapshot,
            ParsedAutomatedTest parsed) {

        this.id = UUID.randomUUID();
        this.snapshot = snapshot;
        this.identifier = parsed.identifier();
        this.className = parsed.className();
        this.methodName = parsed.methodName();
        this.annotation = parsed.annotation();
        this.sourcePath = parsed.sourcePath();
    }

    public UUID getId() {
        return id;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getClassName() {
        return className;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getAnnotation() {
        return annotation;
    }

    public String getSourcePath() {
        return sourcePath;
    }
}
