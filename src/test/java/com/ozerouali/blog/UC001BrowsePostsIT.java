package com.ozerouali.blog;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

class UC001BrowsePostsIT extends BrowserTest {

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-005")
    void givenTenPosts_whenOpenHomePage_thenCoverShowsTheThreeNewest() {
        visit("/");

        assertThat(page.locator(".cover-story strong")).hasText("Post 10");
        assertThat(page.locator(".cover-side a")).hasText(new String[]{"Post 09", "Post 08"});
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-005", "BR-006"})
    void givenTenPosts_whenOpenHomePage_thenListShowsTheSevenNewestWithTheirDetails() {
        visit("/");

        assertThat(titles()).hasText(new String[]{"Post 10", "Post 09", "Post 08", "Post 07", "Post 06", "Post 05", "Post 04"});
        Locator newest = page.locator(".row:visible").first();
        assertThat(newest).containsText("10");
        assertThat(newest).containsText("JCast");
        assertThat(newest).containsText("2026");
    }

    @Test
    @UseCase(id = "UC-001")
    void givenHomePage_whenFilterByTopic_thenShowsOnlyThatTopic() {
        visit("/");

        filter("Java").click();

        assertThat(titles()).hasText(new String[]{"Post 08", "Post 07", "Post 06", "Post 05", "Post 04", "Post 03", "Post 02"});
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A1", businessRules = "BR-005")
    void givenListedPost_whenClickTitle_thenOpensThePost() {
        visit("/?pagina=2");
        assertThat(page.locator(".row:visible .row-number")).hasText(new String[]{"03", "02", "01"});

        page.locator(".row:visible a").last().click();

        assertThat(page.locator("h1")).hasText("Post 01");
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A2", businessRules = "BR-006")
    void givenMoreThanSevenPosts_whenTurnPage_thenShowsTheRest() {
        visit("/");

        pageButton(2).click();

        assertThat(titles()).hasText(new String[]{"Post 03", "Post 02", "Post 01"});
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A2", businessRules = "BR-006")
    void givenSecondPage_whenFilterByTopic_thenStartsAtPageOne() {
        visit("/?pagina=2");

        filter("Java").click();

        assertThat(pageButton(1)).hasAttribute("aria-current", "page");
        assertThat(titles()).hasCount(7);
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A2", businessRules = "BR-006")
    void givenTopicWithOnePost_whenFilterByTopic_thenHidesThePager() {
        visit("/");

        filter("Team").click();

        assertThat(titles()).hasText(new String[]{"Post 09"});
        assertThat(page.locator(".pager")).isHidden();
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-001")
    void givenPostWithThreeTopics_whenChooseTheThird_thenShowsThePost() {
        visit("/");

        filter("Groei").click();

        assertThat(titles()).hasText(new String[]{"Post 09"});
    }

    @Test
    @UseCase(id = "UC-001", scenario = "A3")
    void givenChosenTopicAndPage_whenGoBack_thenKeepsBoth() {
        visit("/?onderwerp=Java&pagina=2");
        page.locator(".row:visible a").first().click();
        assertThat(page.locator("h1")).hasText("Post 01");

        page.goBack();

        assertThat(filter("Java")).hasAttribute("aria-pressed", "true");
        assertThat(pageButton(2)).hasAttribute("aria-current", "page");
        assertThat(titles()).hasText(new String[]{"Post 01"});
    }

    @Test
    @UseCase(id = "UC-001", businessRules = {"BR-002", "BR-003"})
    void givenPublishedPosts_whenOpenHomePage_thenOffersTheirTopicsInAFixedOrder() {
        visit("/");

        assertThat(page.locator("[data-filter]")).hasText(new String[]{"Alles", "Java", "Werk", "Groei", "Team", "JCast"});
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-001")
    void givenFuturePost_whenVisitItsAddress_thenNotFound() {
        visit("/");
        assertThat(page.getByText("Post uit de toekomst")).hasCount(0);

        int status = page.navigate(base() + "/nl/2099/01/01/post-99/").status();

        assertThat(status).isEqualTo(404);
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-004")
    void givenAnyReader_whenOpenHomePage_thenItIsInDutch() {
        visit("/");

        assertThat(page.locator("html")).hasAttribute("lang", "nl");
        assertThat(page.locator(".row time").first()).containsText("januari");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-007")
    void givenNoScripts_whenOpenHomePage_thenShowsEveryPost() {
        openContext(new Browser.NewContextOptions().setJavaScriptEnabled(false));

        visit("/");

        assertThat(titles()).hasCount(10);
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-008")
    void givenOldPageAddress_whenVisit_thenLeadsToTheHomePage() {
        for (String old : new String[]{"/nl/", "/posts/", "/nl/posts/", "/about/", "/nl/about/"}) {
            visit(old);

            page.waitForURL("https://www.ozerouali.com/");
            assertThat(page.locator("#cover-title")).isVisible();
        }
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-009")
    void givenOldPodcastAddress_whenVisit_thenLeadsToJcast() {
        context.route("https://jcast.dev/**", route -> route.fulfill(
                new Route.FulfillOptions().setContentType("text/html").setBody("<h1>JCast</h1>")));

        for (String old : new String[]{"/podcast/", "/nl/podcast/"}) {
            visit(old);

            page.waitForURL("https://jcast.dev/");
            assertThat(page.locator("h1")).hasText("JCast");
        }
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-011")
    void givenUnknownAddressOnPhone_whenVisit_thenOffersTheWayBack() {
        page.setViewportSize(390, 844);
        visit("/bestaat-niet/");
        assertThat(page.locator(".cover-story strong")).hasText("Post 10");

        page.getByText("Terug naar alle posts").click();

        assertThat(titles()).hasCount(7);
    }

    private Locator filter(String name) {
        return page.locator("[data-filter='" + name + "']");
    }

    private Locator pageButton(int number) {
        return page.getByLabel("Pagina " + number, new Page.GetByLabelOptions().setExact(true));
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-012")
    void givenHomePage_whenOpen_thenCanBeFoundAndShared() {
        visit("/");

        assertThat(page).hasTitle("Oumaima - Code, koppigheid en een beetje chaos");
        assertThat(page.locator("meta[property='og:image']"))
                .hasAttribute("content", "https://www.ozerouali.com/assets/img/deel-kaart.png");
        var data = page.locator("script[type='application/ld+json']").textContent();
        assertThat(data).contains("WebSite", "Person", "https://github.com/OumaimaZerouali");
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-012")
    void givenCoverPicture_whenOpenHomePage_thenKeepsRoomForIt() {
        visit("/");

        assertThat(page.locator(".cover-art")).hasAttribute("width", "800");
        assertThat(page.locator(".cover-art")).hasAttribute("height", "800");
    }
}
