package com.ozerouali.blog;

import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

class UC002ReadPostIT extends BrowserTest {

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-001")
    void givenLongPost_whenOpenPost_thenShowsItsHeader() {
        visit(TestPosts.address(10));

        assertThat(page.locator("h1")).hasText("Post 10");
        assertThat(page.locator(".ghost-number").first()).hasText("10");
        assertThat(page.locator(".badge")).containsText("JCast");
        assertThat(page.locator(".badge")).containsText("10 januari 2026");
        assertThat(page.locator(".badge")).containsText("2 min lezen");
    }

    @Test
    @UseCase(id = "UC-002")
    void givenThreeHeadings_whenOpenPost_thenShowsTableOfContents() {
        visit(TestPosts.address(10));

        assertThat(page.locator(".toc a")).hasText(new String[]{"Eerste", "Tweede", "Derde"});
    }

    @Test
    @UseCase(id = "UC-002", scenario = "A1")
    void givenShortPost_whenOpenPost_thenShowsNoTableOfContents() {
        visit(TestPosts.address(2));

        assertThat(page.locator(".episode-body")).containsText("Bericht nummer 2.");
        assertThat(page.locator(".toc")).isHidden();
    }

    @Test
    @UseCase(id = "UC-002")
    void givenPost_whenOpenPost_thenOffersToSuggestAChange() {
        visit(TestPosts.address(10));

        assertThat(page.getByText("Stel een aanpassing voor"))
                .hasAttribute("href", Pattern.compile("/edit/master/content/blog/2026-01-10-post-10\\.md$"));
    }

    @Test
    @UseCase(id = "UC-002", scenario = "A2")
    void givenPost_whenClickShowComments_thenShowsTheComments() {
        context.route("https://giscus.app/client.js", route -> route.fulfill(new Route.FulfillOptions()
                .setContentType("text/javascript")
                .setBody("document.querySelector('.giscus-wrapper').append('REACTIES')")));
        visit(TestPosts.address(10));

        page.getByText("Toon reacties").click();

        assertThat(page.locator(".giscus-wrapper")).containsText("REACTIES");
    }

    @Test
    @UseCase(id = "UC-002", scenario = "A3")
    void givenCommentServiceDown_whenClickShowComments_thenSaysSo() {
        visit(TestPosts.address(10));

        page.getByText("Toon reacties").click();

        assertThat(page.locator(".comments-note")).containsText("niet bereikbaar");
        assertThat(page.getByText("Toon reacties")).isVisible();
        assertThat(page.locator(".next-post")).isVisible();
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-002")
    void givenPost_whenClickNextPost_thenOpensTheOlderOne() {
        visit(TestPosts.address(10));

        page.locator(".next-post").click();

        assertThat(page.locator("h1")).hasText("Post 09");
    }

    @Test
    @UseCase(id = "UC-002", scenario = "A4")
    void givenOldestPost_whenOpenPost_thenOffersNoNextPost() {
        visit(TestPosts.address(1));

        assertThat(page.locator("h1")).hasText("Post 01");
        assertThat(page.locator(".next-post")).hasCount(0);
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-005")
    void givenReaderWhoAsksNothing_whenOpenPost_thenContactsNoOtherSite() {
        visit(TestPosts.address(10));

        assertThat(page.getByText("Toon reacties")).isVisible();
        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(externalRequests()).isEmpty();
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-003")
    void givenFormerAddress_whenVisit_thenLeadsToThePost() {
        visit("/2026/01/09/post-09/");

        page.waitForURL("**" + TestPosts.address(9));
        assertThat(page.locator("h1")).hasText("Post 09");
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-003")
    void givenPublishedAddresses_whenMissing_thenNoneIsMissing() {
        var published = TextFiles.entries(Path.of("src/test/resources/published-addresses.txt"));

        assertThat(SiteAddresses.missing(Path.of("target/roq"), published)).isEmpty();
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-004")
    void givenTheRealSite_whenLargeImages_thenFindsNone() {
        assertThat(ImageCheck.largeImages(Path.of("target/roq"))).isEmpty();
    }
}
