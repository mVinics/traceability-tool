
CREATE TABLE api_operations (
                                id UUID PRIMARY KEY,
                                snapshot_id UUID NOT NULL,
                                operation_id VARCHAR(255) NOT NULL,
                                http_method VARCHAR(10) NOT NULL,
                                path VARCHAR(500) NOT NULL,
                                summary TEXT,

                                CONSTRAINT fk_api_operation_snapshot
                                    FOREIGN KEY (snapshot_id)
                                        REFERENCES artifact_snapshots(id),

                                CONSTRAINT uq_api_operation_snapshot_operation_id
                                    UNIQUE (snapshot_id, operation_id)
);

CREATE INDEX idx_api_operations_snapshot
    ON api_operations(snapshot_id);
