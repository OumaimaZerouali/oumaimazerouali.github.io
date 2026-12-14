package com.ozerouali.blog;

import java.util.Collection;
import java.util.List;

final class Topics {

    static final List<String> ALL =
            List.of("Java", "Security", "Frontend", "Werk", "Groei", "Team", "JCast", "Leven");

    private Topics() {
    }

    static List<String> inUse(Collection<String> used) {
        return ALL.stream().filter(used::contains).toList();
    }
}
