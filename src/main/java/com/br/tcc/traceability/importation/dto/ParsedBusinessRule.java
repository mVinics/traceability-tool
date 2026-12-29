package com.br.tcc.traceability.importation.dto;

public record ParsedBusinessRule(
        String code,
        String title,
        String description,
        String conditions,
        String expectedResult,
        String violation
) {
}
