
CREATE TABLE projects (
                          id UUID PRIMARY KEY,
                          name VARCHAR(150) NOT NULL,
                          description TEXT,
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE artifact_snapshots (
                                    id UUID PRIMARY KEY,
                                    project_id UUID NOT NULL,
                                    version_label VARCHAR(50) NOT NULL,
                                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,

                                    CONSTRAINT fk_snapshot_project
                                        FOREIGN KEY (project_id)
                                            REFERENCES projects(id),

                                    CONSTRAINT uq_project_version
                                        UNIQUE (project_id, version_label)
);
