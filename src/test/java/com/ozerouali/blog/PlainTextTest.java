package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlainTextTest {

    @Test
    void givenHtml_whenOf_thenKeepsOnlyTheWords() {
        assertThat(PlainText.of("<h2 id=\"kop\">Kop</h2>\n<p>Een  <em>zin</em>.</p>")).isEqualTo("Kop Een zin .");
    }

    @Test
    void givenCodeBlock_whenOf_thenLeavesItOut() {
        assertThat(PlainText.of("<p>Voor</p><pre><code>int x = 1;</code></pre><p>Na</p>")).isEqualTo("Voor Na");
    }

    @Test
    void givenEncodedCharacters_whenOf_thenDecodesThem() {
        assertThat(PlainText.of("<p><code>List&lt;String&gt;</code> &amp; &quot;tekst&quot;</p>"))
                .isEqualTo("List<String> & \"tekst\"");
    }

    @Test
    void givenNamesWithSymbols_whenOf_thenKeepsThem() {
        assertThat(PlainText.of("<p>C# en snake_case</p>")).isEqualTo("C# en snake_case");
    }
}
