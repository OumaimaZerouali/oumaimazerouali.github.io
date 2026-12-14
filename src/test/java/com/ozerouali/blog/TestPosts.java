package com.ozerouali.blog;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class TestPosts {

    static final String SUMMARY_WORD = "samenvatting";

    private TestPosts() {
    }

    static void writeTo(Path folder) throws IOException {
        writeJavaPosts(folder);
        writeTeamPost(folder);
        writeLongPost(folder);
        writeFuturePost(folder);
    }

    static String address(int number) {
        return "/nl/2026/01/%02d/post-%02d/".formatted(number, number);
    }

    private static void writeJavaPosts(Path folder) throws IOException {
        for (int number = 1; number <= 8; number++) {
            write(folder, number, "topics: [Java]", number == 1 ? "Kort bericht." : "Bericht nummer " + number + ".");
        }
    }

    private static void writeTeamPost(Path folder) throws IOException {
        write(folder, 9, "topics: [Werk, Team, Groei]\naliases:\n  - /2026/01/09/post-09/", "Over het team.");
    }

    private static void writeLongPost(Path folder) throws IOException {
        String words = (SUMMARY_WORD + " ").repeat(447);
        String code = "```java\n" + "int code = 1;\n".repeat(300) + "```";
        write(folder, 10, "topics: [JCast]\nimage_path: \"/assets/img/zero-avatar.png\"",
                words + "\n\n## Eerste\n\n" + code + "\n\n## Tweede\n\n## Derde\n");
    }

    private static void writeFuturePost(Path folder) throws IOException {
        Files.writeString(folder.resolve("2099-01-01-post-99.md"), """
                ---
                title: "Post uit de toekomst"
                date: 2099-01-01 10:00:00 +0100
                link: /nl/2099/01/01/post-99/
                topics: [Leven]
                ---
                Nog niet.
                """);
    }

    private static void write(Path folder, int number, String extraFields, String body) throws IOException {
        Files.writeString(folder.resolve("2026-01-%02d-post-%02d.md".formatted(number, number)), """
                ---
                title: "Post %02d"
                date: 2026-01-%02d 10:00:00 +0100
                link: %s
                %s
                ---
                %s
                """.formatted(number, number, address(number), extraFields, body));
    }
}
