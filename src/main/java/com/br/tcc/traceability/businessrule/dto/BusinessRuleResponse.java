
package com.br.tcc.traceability.businessrule.dto;

import com.br.tcc.traceability.businessrule.entity.BusinessRule;

import java.util.UUID;

public record BusinessRuleResponse(
        UUID id,
        String code,
        String title,
        String description,
        String conditions,
        String expectedResult,
        String violation
) {
    public static BusinessRuleResponse from(BusinessRule rule) {
        return new BusinessRuleResponse(
                rule.getId(),
                rule.getCode(),
                rule.getTitle(),
                rule.getDescription(),
                rule.getConditions(),
                rule.getExpectedResult(),
                rule.getViolation()
        );
    }
}
