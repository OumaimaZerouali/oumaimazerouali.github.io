package com.ozerouali.blog;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

final class Topics {

    static final List<String> ALL =
            List.of("Java", "Security", "Frontend", "Werk", "Groei", "Team", "JCast", "Leven");

    private Topics() {
    }

    static List<String> of(String topic, String extraTopic) {
        return Stream.of(topic, extraTopic).filter(Objects::nonNull).toList();
    }

    static List<String> inUse(Collection<String> used) {
        return ALL.stream().filter(used::contains).toList();
    }
}
