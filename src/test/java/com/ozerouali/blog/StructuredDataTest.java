package com.ozerouali.blog;

import io.vertx.core.json.JsonObject;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class StructuredDataTest {

    @Test
    void givenTitleThatClosesAScript_whenBlogPosting_thenStaysInsideTheScript() {
        String title = "</script><b>";

        String data = StructuredData.blogPosting(new StructuredData.Article(title, "Tekst", "https://x/",
                "https://x/a.png", ZonedDateTime.parse("2026-01-10T10:00:00+01:00"), "Oumaima"));

        assertThat(data).doesNotContain("<");
        assertThat(new JsonObject(data).getString("headline")).isEqualTo(title);
    }
}
