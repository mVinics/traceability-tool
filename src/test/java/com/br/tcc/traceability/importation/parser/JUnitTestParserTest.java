
package com.br.tcc.traceability.importation.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JUnitTestParserTest {

    private final JUnitTestParser parser =
            new JUnitTestParser();

    @Test
    void shouldExtractJUnitTestMethods() {

        String source = """
                package com.example.orders;

                import org.junit.jupiter.api.Test;

                class OrderTest {

                    @Test
                    void shouldCreateOrder() {
                    }

                    @Test
                    void shouldRejectInvalidOrder() {
                    }

                    void helperMethod() {
                    }
                }
                """;

        var tests = parser.parse(
                source, "OrderTest.java");

        assertEquals(2, tests.size());

        assertEquals(
                "com.example.orders.OrderTest#shouldCreateOrder",
                tests.get(0).identifier()
        );

        assertEquals(
                "com.example.orders.OrderTest#shouldRejectInvalidOrder",
                tests.get(1).identifier()
        );
    }

    @Test
    void shouldHandleParameterizedTests() {

        String source = """
                package com.example;

                class ProductTest {

                    @ParameterizedTest
                    void shouldValidateQuantity(int quantity) {
                    }
                }
                """;

        var tests = parser.parse(
                source, "ProductTest.java");

        assertEquals(1, tests.size());
        assertEquals("ParameterizedTest", tests.get(0).annotation());
    }

    @Test
    void shouldRejectEmptySource() {

        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse("", "Empty.java")
        );
    }
}
