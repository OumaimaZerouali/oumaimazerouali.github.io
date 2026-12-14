package com.ozerouali.blog;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Element;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UC007FeedIT {

    @Test
    @UseCase(id = "UC-007")
    void givenPublishedPosts_whenReadFeed_thenListsThemNewestFirst() throws Exception {
        assertThat(items()).extracting(item -> Feed.text(item, "title"))
                .containsExactly("Post 10", "Post 09", "Post 08", "Post 07", "Post 06", "Post 05", "Post 04", "Post 03", "Post 02", "Post 01");
    }

    @Test
    @UseCase(id = "UC-007")
    void givenPublishedPost_whenReadFeed_thenHasItsAddressAndDate() throws Exception {
        Element newest = items().getFirst();

        assertThat(Feed.text(newest, "link")).isEqualTo("https://www.ozerouali.com" + TestPosts.address(10));
        assertThat(Feed.text(newest, "pubDate")).contains("10 Jan 2026");
    }

    @Test
    @UseCase(id = "UC-007", businessRules = "BR-001")
    void givenLongPost_whenReadFeed_thenSummarisesItsFirstWholeWords() throws Exception {
        assertThat(Feed.text(items().getFirst(), "description"))
                .isEqualTo((TestPosts.SUMMARY_WORD + " ").repeat(13).strip() + "...");
    }

    private static List<Element> items() throws Exception {
        return Feed.items(FixtureSite.get().resolve("feed.xml"));
    }
}
