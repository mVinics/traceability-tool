
package com.br.tcc.traceability.importation.parser;

import com.br.tcc.traceability.importation.dto.ParsedApiOperation;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OpenApiOperationParserTest {

    private final OpenApiOperationParser parser =
            new OpenApiOperationParser();

    @Test
    void shouldExtractAllTwentyTwoOperations() throws Exception {

        String yaml;

        try (InputStream input = getClass().getResourceAsStream(
                "/fixtures/benchmark-api-v1-openapi.yaml")) {

            assertNotNull(input, "OpenAPI fixture not found");

            yaml = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );
        }

        List<ParsedApiOperation> operations =
                parser.parse(yaml);

        assertEquals(22, operations.size());

        var ids = operations.stream()
                .map(ParsedApiOperation::operationId)
                .toList();

        assertEquals(22, new HashSet<>(ids).size());

        for (ParsedApiOperation operation : operations) {
            assertFalse(operation.operationId().isBlank());
            assertFalse(operation.httpMethod().isBlank());
            assertTrue(operation.path().startsWith("/"));
        }
    }

    @Test
    void shouldRejectEmptyDocument() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(" ")
        );
    }

    @Test
    void shouldRejectDuplicateOperationIds() {

        String yaml = """
                openapi: 3.0.3
                paths:
                  /customers:
                    get:
                      operationId: duplicatedId
                  /products:
                    get:
                      operationId: duplicatedId
                """;

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(yaml)
        );
    }
}
