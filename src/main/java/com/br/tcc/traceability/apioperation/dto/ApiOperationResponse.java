
package com.br.tcc.traceability.apioperation.dto;

import com.br.tcc.traceability.apioperation.entity.ApiOperation;

import java.util.UUID;

public record ApiOperationResponse(
        UUID id,
        String operationId,
        String httpMethod,
        String path,
        String summary
) {
    public static ApiOperationResponse from(ApiOperation operation) {
        return new ApiOperationResponse(
                operation.getId(),
                operation.getOperationId(),
                operation.getHttpMethod(),
                operation.getPath(),
                operation.getSummary()
        );
    }
}
