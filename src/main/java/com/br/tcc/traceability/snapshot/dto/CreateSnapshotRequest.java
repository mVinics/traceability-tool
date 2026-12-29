package com.br.tcc.traceability.snapshot.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSnapshotRequest(
        @NotBlank
        @Size(max = 50)
        String versionLabel
) {
}
