
package com.br.tcc.traceability.automatedtest.dto;

import com.br.tcc.traceability.automatedtest.entity.AutomatedTest;

import java.util.UUID;

public record AutomatedTestResponse(
        UUID id,
        String identifier,
        String className,
        String methodName,
        String annotation,
        String sourcePath
) {
    public static AutomatedTestResponse from(AutomatedTest test) {
        return new AutomatedTestResponse(
                test.getId(),
                test.getIdentifier(),
                test.getClassName(),
                test.getMethodName(),
                test.getAnnotation(),
                test.getSourcePath()
        );
    }
}
