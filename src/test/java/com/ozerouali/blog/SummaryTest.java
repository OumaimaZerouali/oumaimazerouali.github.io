package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryTest {

    @Test
    @UseCase(id = "UC-007", businessRules = "BR-001")
    void givenShortText_whenOf_thenReturnsAllOfIt() {
        assertThat(Summary.of("Kort bericht.")).isEqualTo("Kort bericht.");
    }

    @Test
    @UseCase(id = "UC-007", businessRules = "BR-001")
    void givenLongText_whenOf_thenStopsAfterAWholeWord() {
        assertThat(Summary.of("samenvatting ".repeat(20)))
                .isEqualTo("samenvatting ".repeat(13).strip() + "...");
    }

    @Test
    void givenOneVeryLongWord_whenOf_thenCutsTheWord() {
        assertThat(Summary.of("a".repeat(300))).isEqualTo("a".repeat(Summary.MAX_LENGTH) + "...");
    }
}
