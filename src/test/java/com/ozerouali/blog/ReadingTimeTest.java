package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReadingTimeTest {

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001")
    void givenFewWords_whenMinutesFor_thenOneMinute() {
        assertThat(ReadingTime.minutesFor("Kort bericht.")).isEqualTo(1);
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001")
    void givenFourHundredWords_whenMinutesFor_thenTwoMinutes() {
        assertThat(ReadingTime.minutesFor("woord ".repeat(400))).isEqualTo(2);
    }
}
