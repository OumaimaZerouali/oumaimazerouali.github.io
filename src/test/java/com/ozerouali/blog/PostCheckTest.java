package com.ozerouali.blog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class PostCheckTest {

    @TempDir
    Path folder;

    @Test
    @UseCase(id = "UC-006", businessRules = "BR-001")
    void givenTheRealPosts_whenFindProblems_thenFindsNone() {
        assertThat(PostCheck.findProblems(Path.of("content/blog"))).isEmpty();
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-001")
    void givenPostWithoutRequiredFields_whenFindProblems_thenNamesEveryMissingField() throws IOException {
        write("empty.md", "link: /nl/2026/01/01/empty/");

        assertThat(PostCheck.findProblems(folder)).containsExactly(
                "empty.md: title is missing", "empty.md: date is missing",
                "empty.md: topics is missing, write it like topics: [Java, Werk]");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-001")
    void givenUnknownTopic_whenFindProblems_thenNamesTheTopic() throws IOException {
        write("topic.md", "title: T\ndate: 2026-01-02\ntopics: [Java, Koken]\nlink: /nl/2026/01/02/topic/");

        assertThat(PostCheck.findProblems(folder))
                .singleElement().asString().startsWith("topic.md: unknown topic 'Koken'");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-001")
    void givenAddressWithAnotherDay_whenFindProblems_thenReportsTheMismatch() throws IOException {
        write("day.md", "title: T\ndate: 2026-01-03\ntopics: [Java]\nlink: /nl/2026/01/04/day/");

        assertThat(PostCheck.findProblems(folder))
                .containsExactly("day.md: link /nl/2026/01/04/day/ does not match date 2026-01-03");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-001")
    void givenTwoPostsWithOneAddress_whenFindProblems_thenReportsTheSecond() throws IOException {
        String fields = "title: T\ndate: 2026-01-03\ntopics: [Java]\nlink: /nl/2026/01/03/same/";
        write("a.md", fields);
        write("b.md", fields);

        assertThat(PostCheck.findProblems(folder)).containsExactly("b.md: same address as a.md");
    }

    private void write(String file, String fields) throws IOException {
        Files.writeString(folder.resolve(file), "---\n" + fields + "\n---\nTekst\n");
    }
}
