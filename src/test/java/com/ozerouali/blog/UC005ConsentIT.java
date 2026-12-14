package com.ozerouali.blog;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.LoadState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

class UC005ConsentIT extends BrowserTest {

    private static final String PROVIDER = "https://www.googletagmanager.com/**";

    private final List<String> analytics = new ArrayList<>();

    @BeforeEach
    void fakeAnalyticsProvider() {
        analytics.clear();
        context.route(PROVIDER, this::answerAsProvider);
    }

    @Test
    @UseCase(id = "UC-005")
    void givenNewReader_whenAccept_thenMeasuresTheVisit() {
        visit("/");

        accept();

        assertThat(banner()).isHidden();
    }

    @Test
    @UseCase(id = "UC-005")
    void givenReaderWhoAccepted_whenReload_thenMeasuresWithoutAskingAgain() {
        visit("/");
        accept();

        reload();

        assertThat(banner()).isHidden();
        assertThat(analytics).hasSize(2);
    }

    @Test
    @UseCase(id = "UC-005", scenario = "A1")
    void givenReaderWhoDeclined_whenReload_thenMeasuresNothing() {
        visit("/");
        decline();

        reload();

        assertThat(banner()).isHidden();
        assertThat(analytics).isEmpty();
    }

    @Test
    @UseCase(id = "UC-005", scenario = "A1")
    void givenReaderWhoDeclined_whenOpenCookieSettings_thenAsksAgain() {
        visit("/");
        decline();

        page.locator("#cookie-settings").click();

        assertThat(banner()).isVisible();
    }

    @Test
    @UseCase(id = "UC-005", scenario = "A2")
    void givenBlockedStorage_whenReload_thenAsksAgain() {
        context.addInitScript("Storage.prototype.setItem = () => { throw new Error('blocked') };"
                + "Storage.prototype.getItem = () => { throw new Error('blocked') };");
        visit("/");
        accept();

        reload();

        assertThat(banner()).isVisible();
        assertThat(analytics).hasSize(1);
    }

    @Test
    @UseCase(id = "UC-005", businessRules = "BR-001")
    void givenNoConsent_whenBrowse_thenLoadsNothingFromOutside() {
        visit("/");
        assertThat(banner()).isVisible();

        visit(TestPosts.address(10));

        page.waitForLoadState(LoadState.NETWORKIDLE);
        assertThat(analytics).isEmpty();
        assertThat(externalRequests()).isEmpty();
    }

    private void answerAsProvider(Route route) {
        analytics.add(route.request().url());
        route.fulfill(new Route.FulfillOptions().setContentType("text/javascript").setBody(""));
    }

    private void accept() {
        page.waitForRequest(PROVIDER, () -> page.getByText("Ja, is goed").click());
    }

    private void decline() {
        page.getByText("Nee, liever niet").click();
    }

    private void reload() {
        page.reload();
        page.waitForLoadState(LoadState.NETWORKIDLE);
    }

    private Locator banner() {
        return page.locator("#cookie-banner");
    }
}
