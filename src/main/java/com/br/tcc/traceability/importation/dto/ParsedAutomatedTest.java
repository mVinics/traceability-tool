
package com.br.tcc.traceability.importation.dto;

public record ParsedAutomatedTest(
        String identifier,
        String className,
        String methodName,
        String annotation,
        String sourcePath
) {
}
