package com.br.tcc.traceability.importation.dto;

public record ParsedApiOperation(
        String operationId,
        String httpMethod,
        String path,
        String summary
) {
}
