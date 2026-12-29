
package com.br.tcc.traceability.importation.parser;

import com.br.tcc.traceability.importation.dto.ParsedApiOperation;
import org.springframework.stereotype.Component;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class OpenApiOperationParser {

    private static final Set<String> HTTP_METHODS = Set.of(
            "get", "post", "put", "patch",
            "delete", "head", "options", "trace"
    );

    public List<ParsedApiOperation> parse(String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "OpenAPI content must not be empty");
        }

        LoaderOptions options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setCodePointLimit(3_000_000);

        Yaml yaml = new Yaml(new SafeConstructor(options));

        Object loaded;

        try {
            loaded = yaml.load(content);
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException(
                    "Invalid OpenAPI YAML", ex);
        }

        if (!(loaded instanceof Map<?, ?> document)) {
            throw new IllegalArgumentException(
                    "OpenAPI document must be a mapping");
        }

        if (!document.containsKey("openapi")) {
            throw new IllegalArgumentException(
                    "Missing OpenAPI version");
        }

        Object pathsValue = document.get("paths");

        if (!(pathsValue instanceof Map<?, ?> paths)) {
            throw new IllegalArgumentException(
                    "Missing or invalid OpenAPI paths");
        }

        List<ParsedApiOperation> operations =
                new ArrayList<>();

        Set<String> operationIds =
                new java.util.HashSet<>();

        for (Map.Entry<?, ?> pathEntry : paths.entrySet()) {

            String path = String.valueOf(pathEntry.getKey());

            if (!(pathEntry.getValue() instanceof Map<?, ?> pathItem)) {
                throw new IllegalArgumentException(
                        "Invalid path item: " + path);
            }

            for (Map.Entry<?, ?> methodEntry : pathItem.entrySet()) {

                String method = String.valueOf(
                        methodEntry.getKey()
                ).toLowerCase(Locale.ROOT);

                if (!HTTP_METHODS.contains(method)) {
                    continue;
                }

                if (!(methodEntry.getValue() instanceof Map<?, ?> operation)) {
                    throw new IllegalArgumentException(
                            "Invalid operation at " + method + " " + path);
                }

                Object idValue = operation.get("operationId");

                if (!(idValue instanceof String operationId)
                        || operationId.isBlank()) {

                    throw new IllegalArgumentException(
                            "Missing operationId at "
                                    + method + " " + path);
                }

                if (!operationIds.add(operationId)) {
                    throw new IllegalArgumentException(
                            "Duplicate operationId: " + operationId);
                }

                Object summaryValue = operation.get("summary");

                String summary = summaryValue instanceof String
                        ? (String) summaryValue
                        : null;

                operations.add(new ParsedApiOperation(
                        operationId,
                        method.toUpperCase(Locale.ROOT),
                        path,
                        summary
                ));
            }
        }

        if (operations.isEmpty()) {
            throw new IllegalArgumentException(
                    "No REST operations found");
        }

        return List.copyOf(operations);
    }
}
