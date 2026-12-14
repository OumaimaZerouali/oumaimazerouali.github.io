package com.ozerouali.blog;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TopicsTest {

    @Test
    void givenNoSecondTopic_whenOf_thenReturnsOneTopic() {
        assertThat(Topics.of("Java", null)).containsExactly("Java");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-002", "BR-003"})
    void givenUsedTopics_whenInUse_thenReturnsThemInTheFixedOrder() {
        assertThat(Topics.inUse(List.of("Team", "Java", "Team"))).containsExactly("Java", "Team");
    }
}
