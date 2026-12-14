package com.ozerouali.blog;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

final class FrontMatter {

    private static final Pattern SEPARATOR = Pattern.compile("(?m)^---[ \\t]*$");
    private static final Pattern FIELD = Pattern.compile("(?m)^(\\w+):[ \\t]*(.*)$");

    private final Map<String, String> fields;

    private FrontMatter(Map<String, String> fields) {
        this.fields = fields;
    }

    static Optional<FrontMatter> of(Path post) {
        String[] parts = SEPARATOR.split(TextFiles.read(post), 3);
        return parts.length < 3 ? Optional.empty() : Optional.of(new FrontMatter(parse(parts[1])));
    }

    String get(String field) {
        return fields.getOrDefault(field, "");
    }

    private static Map<String, String> parse(String block) {
        Map<String, String> fields = new HashMap<>();
        FIELD.matcher(block).results()
                .forEach(match -> fields.put(match.group(1), unquote(match.group(2))));
        return fields;
    }

    private static String unquote(String value) {
        return value.strip().replaceAll("^[\"']|[\"']$", "");
    }
}
