package com.ozerouali.blog;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

final class PostCheck {

    private static final Pattern ADDRESS = Pattern.compile("/nl/(\\d{4})/(\\d{2})/(\\d{2})/[a-z0-9-]+/");

    private PostCheck() {
    }

    static List<String> findProblems(Path folder) {
        List<String> problems = new ArrayList<>();
        Map<String, String> addresses = new HashMap<>();
        for (Path post : TextFiles.withEnding(folder, ".md")) {
            String name = post.getFileName().toString();
            problemsIn(post, name, addresses).forEach(problem -> problems.add(name + ": " + problem));
        }
        return problems;
    }

    private static List<String> problemsIn(Path post, String name, Map<String, String> addresses) {
        Optional<FrontMatter> frontMatter = FrontMatter.of(post);
        if (frontMatter.isEmpty()) {
            return List.of("no front matter between two --- lines");
        }
        FrontMatter fields = frontMatter.get();
        return Stream.of(
                        missingFields(fields),
                        missingTopics(fields),
                        unknownTopics(fields),
                        wrongAddress(fields),
                        duplicateAddress(fields.get("link"), name, addresses))
                .flatMap(List::stream)
                .toList();
    }

    private static List<String> missingFields(FrontMatter fields) {
        return Stream.of("title", "date", "link")
                .filter(required -> fields.get(required).isEmpty())
                .map(required -> required + " is missing")
                .toList();
    }

    private static List<String> missingTopics(FrontMatter fields) {
        return fields.list("topics").isEmpty()
                ? List.of("topics is missing, write it like topics: [Java, Werk]")
                : List.of();
    }

    private static List<String> unknownTopics(FrontMatter fields) {
        return fields.list("topics").stream()
                .filter(topic -> !Topics.ALL.contains(topic))
                .map(topic -> "unknown topic '" + topic + "', choose from " + Topics.ALL)
                .toList();
    }

    private static List<String> wrongAddress(FrontMatter fields) {
        String link = fields.get("link");
        String date = fields.get("date");
        if (link.isEmpty() || date.isEmpty()) {
            return List.of();
        }
        Matcher address = ADDRESS.matcher(link);
        if (!address.matches()) {
            return List.of("link must look like /nl/YYYY/MM/DD/slug/ but is " + link);
        }
        return differentDay(address, date);
    }

    private static List<String> differentDay(Matcher address, String date) {
        try {
            LocalDate day = LocalDate.parse(date.substring(0, Math.min(10, date.length())));
            String inAddress = address.group(1) + "-" + address.group(2) + "-" + address.group(3);
            return day.toString().equals(inAddress) ? List.of()
                    : List.of("link " + address.group() + " does not match date " + day);
        } catch (DateTimeParseException e) {
            return List.of("date must start with YYYY-MM-DD but is " + date);
        }
    }

    private static List<String> duplicateAddress(String link, String name, Map<String, String> addresses) {
        if (link.isEmpty()) {
            return List.of();
        }
        String other = addresses.putIfAbsent(link, name);
        return other == null ? List.of() : List.of("same address as " + other);
    }
}
