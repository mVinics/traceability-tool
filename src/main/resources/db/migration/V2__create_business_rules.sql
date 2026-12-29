CREATE TABLE business_rules (
                                id UUID PRIMARY KEY,
                                snapshot_id UUID NOT NULL,
                                code VARCHAR(20) NOT NULL,
                                title VARCHAR(255) NOT NULL,
                                description TEXT NOT NULL,
                                conditions TEXT NOT NULL,
                                expected_result TEXT NOT NULL,
                                violation TEXT NOT NULL,

                                CONSTRAINT fk_business_rule_snapshot
                                    FOREIGN KEY (snapshot_id)
                                        REFERENCES artifact_snapshots(id),

                                CONSTRAINT uq_business_rule_snapshot_code
                                    UNIQUE (snapshot_id, code)
);

CREATE INDEX idx_business_rules_snapshot
    ON business_rules(snapshot_id);
