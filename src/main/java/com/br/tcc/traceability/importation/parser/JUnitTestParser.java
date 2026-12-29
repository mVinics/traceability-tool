
package com.br.tcc.traceability.importation.parser;

import com.github.javaparser.JavaParser;
import com.github.javaparser.ParserConfiguration;
import com.br.tcc.traceability.importation.dto.ParsedAutomatedTest;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Component
public class JUnitTestParser {

    private static final Set<String> TEST_ANNOTATIONS = Set.of(
            "Test",
            "ParameterizedTest",
            "RepeatedTest",
            "TestFactory",
            "TestTemplate"
    );

    public List<ParsedAutomatedTest> parse(
            String javaSource,
            String sourcePath) {

        if (javaSource == null || javaSource.isBlank()) {
            throw new IllegalArgumentException(
                    "Java source must not be empty");
        }

        var configuration = new ParserConfiguration()
                .setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_25);

        var parser = new JavaParser(configuration);

        var result = parser.parse(javaSource);

        if (!result.isSuccessful() || result.getResult().isEmpty()) {
            throw new IllegalArgumentException(
                    "Unable to parse Java source: "
                            + sourcePath
                            + " - "
                            + result.getProblems()
            );
        }

        var compilationUnit = result.getResult().orElseThrow();

        String packageName = compilationUnit.getPackageDeclaration()
                .map(declaration -> declaration.getNameAsString())
                .orElse("");

        List<ParsedAutomatedTest> tests = new ArrayList<>();

        for (MethodDeclaration method :
                compilationUnit.findAll(MethodDeclaration.class)) {

            var testAnnotation = method.getAnnotations()
                    .stream()
                    .map(annotation -> annotation.getNameAsString())
                    .filter(name -> {
                        String simpleName = name.substring(
                                name.lastIndexOf('.') + 1);
                        return TEST_ANNOTATIONS.contains(simpleName);
                    })
                    .findFirst();

            if (testAnnotation.isEmpty()) {
                continue;
            }

            var owningClass = method.findAncestor(
                    ClassOrInterfaceDeclaration.class);

            if (owningClass.isEmpty()) {
                continue;
            }

            List<String> classParts = new ArrayList<>();

            var current = owningClass.get();

            while (current != null) {
                classParts.add(current.getNameAsString());

                current = current.findAncestor(
                                ClassOrInterfaceDeclaration.class)
                        .orElse(null);
            }

            Collections.reverse(classParts);

            String className = String.join(".", classParts);

            String qualifiedClassName = packageName.isEmpty()
                    ? className
                    : packageName + "." + className;

            String methodName = method.getNameAsString();

            String identifier =
                    qualifiedClassName + "#" + methodName;

            tests.add(new ParsedAutomatedTest(
                    identifier,
                    qualifiedClassName,
                    methodName,
                    testAnnotation.get(),
                    sourcePath
            ));
        }

        return List.copyOf(tests);
    }
}
