package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpeningQuoteTest {

    @Test
    void givenOpeningQuote_whenRemoveFrom_thenStartsWithTheText() {
        String html = "\n<blockquote>\n<p>Quote</p>\n</blockquote>\n<p>Tekst</p>";

        assertThat(OpeningQuote.removeFrom(html)).isEqualTo("<p>Tekst</p>");
    }

    @Test
    void givenQuoteFurtherOn_whenRemoveFrom_thenKeepsIt() {
        String html = "<p>Tekst</p><blockquote>Quote</blockquote>";

        assertThat(OpeningQuote.removeFrom(html)).isEqualTo(html);
    }
}
