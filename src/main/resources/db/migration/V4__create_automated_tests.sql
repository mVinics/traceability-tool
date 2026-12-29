
CREATE TABLE automated_tests (
                                 id UUID PRIMARY KEY,
                                 snapshot_id UUID NOT NULL,
                                 identifier VARCHAR(500) NOT NULL,
                                 class_name VARCHAR(400) NOT NULL,
                                 method_name VARCHAR(255) NOT NULL,
                                 annotation VARCHAR(80) NOT NULL,
                                 source_path VARCHAR(1000) NOT NULL,

                                 CONSTRAINT fk_automated_test_snapshot
                                     FOREIGN KEY (snapshot_id)
                                         REFERENCES artifact_snapshots(id),

                                 CONSTRAINT uq_automated_test_snapshot_identifier
                                     UNIQUE (snapshot_id, identifier)
);

CREATE INDEX idx_automated_tests_snapshot
    ON automated_tests(snapshot_id);
