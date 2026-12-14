package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MetaDescriptionTest {

    @Test
    void givenShortText_whenOf_thenKeepsIt() {
        assertThat(MetaDescription.of("Kort bericht.", "Blog")).isEqualTo("Kort bericht.");
    }

    @Test
    void givenNoText_whenOf_thenUsesTheFallback() {
        assertThat(MetaDescription.of("", "Blog")).isEqualTo("Blog");
    }

    @Test
    void givenLongText_whenOf_thenCutsAtAWholeWord() {
        String description = MetaDescription.of("woord ".repeat(60), "Blog");

        assertThat(description).hasSizeLessThanOrEqualTo(160).endsWith("woord...");
    }
}
