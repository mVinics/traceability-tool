
package com.br.tcc.traceability.businessrule.entity;

import com.br.tcc.traceability.importation.dto.ParsedBusinessRule;
import com.br.tcc.traceability.snapshot.entity.ArtifactSnapshot;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "business_rules")
public class BusinessRule {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "snapshot_id", nullable = false)
    private ArtifactSnapshot snapshot;

    @Column(nullable = false, length = 20)
    private String code;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(nullable = false, columnDefinition = "text")
    private String conditions;

    @Column(name = "expected_result",
            nullable = false, columnDefinition = "text")
    private String expectedResult;

    @Column(nullable = false, columnDefinition = "text")
    private String violation;

    protected BusinessRule() {
    }

    public BusinessRule(
            ArtifactSnapshot snapshot,
            ParsedBusinessRule parsed) {

        this.id = UUID.randomUUID();
        this.snapshot = snapshot;
        this.code = parsed.code();
        this.title = parsed.title();
        this.description = parsed.description();
        this.conditions = parsed.conditions();
        this.expectedResult = parsed.expectedResult();
        this.violation = parsed.violation();
    }

    public UUID getId() {
        return id;
    }

    public ArtifactSnapshot getSnapshot() {
        return snapshot;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getConditions() {
        return conditions;
    }

    public String getExpectedResult() {
        return expectedResult;
    }

    public String getViolation() {
        return violation;
    }
}
