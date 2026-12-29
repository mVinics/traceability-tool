
package com.br.tcc.traceability.importation.parser;

import com.br.tcc.traceability.importation.dto.ParsedBusinessRule;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class BusinessRuleMarkdownParserTest {

    private final BusinessRuleMarkdownParser parser =
            new BusinessRuleMarkdownParser();

    @Test
    void shouldExtractAllFifteenBusinessRules() throws Exception {

        String markdown;

        try (InputStream input = getClass().getResourceAsStream(
                "/fixtures/business-rules-v1.md")) {

            assertNotNull(input, "Fixture not found");

            markdown = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        List<ParsedBusinessRule> rules = parser.parse(markdown);

        assertEquals(15, rules.size());

        List<String> expectedCodes = IntStream
                .rangeClosed(1, 15)
                .mapToObj(n -> "RN-%03d".formatted(n))
                .toList();

        assertEquals(
                expectedCodes,
                rules.stream().map(ParsedBusinessRule::code).toList()
        );

        for (ParsedBusinessRule rule : rules) {
            assertFalse(rule.title().isBlank());
            assertFalse(rule.description().isBlank());
            assertFalse(rule.conditions().isBlank());
            assertFalse(rule.expectedResult().isBlank());
            assertFalse(rule.violation().isBlank());
        }
    }

    @Test
    void shouldRejectDuplicateRuleCodes() {
        String markdown = """
                ## RN-001 — Primeira regra
                ## RN-001 — Segunda regra
                """;

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(markdown)
        );
    }

    @Test
    void shouldRejectEmptyMarkdown() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(" ")
        );
    }
}
