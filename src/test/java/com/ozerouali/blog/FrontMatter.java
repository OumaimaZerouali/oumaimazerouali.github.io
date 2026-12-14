package com.ozerouali.blog;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class FrontMatter {

    private static final Pattern SEPARATOR = Pattern.compile("(?m)^---[ \\t]*$");
    private static final Pattern FIELD = Pattern.compile("(?m)^(\\w+):[ \\t]*(.*)$");

    private static final Pattern INLINE_LIST = Pattern.compile("\\[(.*)]");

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

    List<String> list(String field) {
        Matcher list = INLINE_LIST.matcher(get(field));
        if (!list.matches()) {
            return List.of();
        }
        return Stream.of(list.group(1).split(","))
                .map(FrontMatter::unquote)
                .filter(item -> !item.isEmpty())
                .toList();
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
