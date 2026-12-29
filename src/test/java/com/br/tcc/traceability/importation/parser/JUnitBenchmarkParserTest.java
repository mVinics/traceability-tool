
package com.br.tcc.traceability.importation.parser;

import com.br.tcc.traceability.importation.dto.ParsedAutomatedTest;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JUnitBenchmarkParserTest {

    private final JUnitTestParser parser = new JUnitTestParser();

    @Test
    void shouldExtractTestsFromRealBenchmark() throws IOException {

        Path testDirectory = Path.of(
                "..", "benchmark-api", "src", "test", "java"
        ).toAbsolutePath().normalize();

        assertTrue(
                Files.isDirectory(testDirectory),
                "Benchmark test directory not found: " + testDirectory
        );

        List<Path> javaFiles;

        try (var paths = Files.walk(testDirectory)) {
            javaFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .toList();
        }

        assertFalse(javaFiles.isEmpty(),
                "No Java test files found");

        List<ParsedAutomatedTest> allTests = new ArrayList<>();

        for (Path file : javaFiles) {

            String source = Files.readString(
                    file, StandardCharsets.UTF_8
            );

            String relativePath = testDirectory
                    .relativize(file)
                    .toString()
                    .replace('\\', '/');

            List<ParsedAutomatedTest> extracted;

            try {
                extracted = parser.parse(source, relativePath);
            } catch (RuntimeException exception) {
                throw new AssertionError(
                        "Failed to parse: " + relativePath,
                        exception
                );
            }

            allTests.addAll(extracted);
        }

        var identifiers = allTests.stream()
                .map(ParsedAutomatedTest::identifier)
                .toList();

        System.out.println("\n=== BENCHMARK JUNIT ===");
        System.out.println("Java files: " + javaFiles.size());
        System.out.println("Test methods: " + allTests.size());

        allTests.stream()
                .sorted((a, b) ->
                        a.identifier().compareTo(b.identifier()))
                .forEach(test ->
                        System.out.println(test.identifier())
                );

        assertTrue(
                allTests.size() >= 30,
                "Expected at least 30 test methods"
        );

        assertEquals(
                identifiers.size(),
                new HashSet<>(identifiers).size(),
                "Duplicated test identifiers found"
        );
    }
}
