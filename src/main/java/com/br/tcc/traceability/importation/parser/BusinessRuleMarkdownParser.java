
package com.br.tcc.traceability.importation.parser;

import com.br.tcc.traceability.importation.dto.ParsedBusinessRule;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class BusinessRuleMarkdownParser {

    private static final Pattern RULE_HEADING = Pattern.compile(
            "(?m)^##\\s+(RN-\\d{3})\\s+[—–-]\\s+(.+?)\\s*$"
    );

    private static final Pattern SECTION = Pattern.compile(
            "(?m)^\\*\\*(Descrição|Condições|Resultado esperado|Violação):\\*\\*\\s*"
    );

    public List<ParsedBusinessRule> parse(String markdown) {
        if (markdown == null || markdown.isBlank()) {
            throw new IllegalArgumentException(
                    "Markdown content must not be empty");
        }

        Matcher matcher = RULE_HEADING.matcher(markdown);
        List<ParsedBusinessRule> rules = new ArrayList<>();
        Set<String> codes = new HashSet<>();

        while (matcher.find()) {
            String code = matcher.group(1);
            String title = matcher.group(2).trim();

            if (!codes.add(code)) {
                throw new IllegalArgumentException(
                        "Duplicate business rule: " + code);
            }

            int sectionStart = matcher.end();
            int sectionEnd = markdown.length();

            Matcher nextRule = RULE_HEADING.matcher(markdown);
            if (nextRule.find(sectionStart)) {
                sectionEnd = nextRule.start();
            }

            String content = markdown.substring(
                    sectionStart, sectionEnd);

            rules.add(new ParsedBusinessRule(
                    code,
                    title,
                    extract(content, "Descrição"),
                    extract(content, "Condições"),
                    extract(content, "Resultado esperado"),
                    extract(content, "Violação")
            ));
        }

        if (rules.isEmpty()) {
            throw new IllegalArgumentException(
                    "No business rules found in Markdown");
        }

        return List.copyOf(rules);
    }

    private String extract(String content, String field) {
        Matcher matcher = SECTION.matcher(content);

        while (matcher.find()) {
            if (matcher.group(1).equals(field)) {
                int start = matcher.end();
                int end = content.length();

                if (matcher.find()) {
                    end = matcher.start();
                }

                String value = content.substring(start, end).trim();

                if (value.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Empty field: " + field);
                }

                return value;
            }
        }

        throw new IllegalArgumentException(
                "Missing field: " + field);
    }
}
