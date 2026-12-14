package com.ozerouali.blog;

import com.microsoft.playwright.options.ForcedColors;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.assertj.core.api.Assertions.assertThat;

class AccessibilityIT extends BrowserTest {

    private static final Path SITE = Path.of("target/roq").toAbsolutePath();

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-010")
    void givenHomeAndNotFoundPage_whenViolations_thenFindsNone() {
        assertThat(violationsOnDesktopAndPhone(List.of("/", "/404.html"))).isEmpty();
    }

    @Test
    @UseCase(id = "UC-002", businessRules = "BR-006")
    void givenEveryRealPost_whenViolations_thenFindsNone() {
        List<String> posts = postAddresses();
        assertThat(posts).isNotEmpty();

        assertThat(violationsOnDesktopAndPhone(posts)).isEmpty();
    }

    @Test
    @UseCase(id = "UC-005", businessRules = "BR-002")
    void givenCookieBanner_whenPressTab_thenReachesItFirst() {
        visit("/");

        pressTab();
        pressTab();

        assertThat(page.locator("#accept-cookies")).isFocused();
    }

    @Test
    @UseCase(id = "UC-005", businessRules = "BR-002")
    void givenCookieBannerOnPhone_whenPressTab_thenNeverCoversTheFocus() {
        page.setViewportSize(360, 640);
        visit("/");

        for (int presses = 1; presses <= 30; presses++) {
            pressTab();
            assertThat(focusIsVisible()).as("focus visible after tab %d", presses).isTrue();
        }
    }

    @Test
    @UseCase(id = "UC-005", businessRules = "BR-002")
    void givenReopenedBanner_whenChoose_thenFocusReturnsToCookieSettings() {
        visit("/");
        page.locator("#decline-cookies").click();
        page.locator("#cookie-settings").click();
        assertThat(page.locator("#accept-cookies")).isFocused();

        page.keyboard().press("Enter");

        assertThat(page.locator("#cookie-settings")).isFocused();
    }

    @Test
    @UseCase(id = "UC-001", businessRules = "BR-010")
    void givenHighContrast_whenOpenHomePage_thenShowsTheChosenTopic() {
        page.emulateMedia(new com.microsoft.playwright.Page.EmulateMediaOptions().setForcedColors(ForcedColors.ACTIVE));

        visit("/");

        assertThat(underline("[data-filter=Java]")).isNotEqualTo(underline("[data-filter=all]"));
    }

    private List<String> violationsOnDesktopAndPhone(List<String> addresses) {
        List<String> found = new ArrayList<>();
        try (var realSite = new StaticSite(SITE)) {
            for (int width : new int[]{1280, 320}) {
                page.setViewportSize(width, 800);
                for (String address : addresses) {
                    page.navigate(realSite.url() + address);
                    Accessibility.violations(page).forEach(v -> found.add(address + " at " + width + " px: " + v));
                }
            }
        }
        return found;
    }

    private static List<String> postAddresses() {
        return TextFiles.withEnding(SITE.resolve("nl"), "index.html").stream()
                .map(SITE::relativize)
                .filter(file -> file.getNameCount() == 6)
                .map(file -> "/" + file.getParent().toString().replace('\\', '/') + "/")
                .toList();
    }

    private void pressTab() {
        page.keyboard().press("Tab");
    }

    private boolean focusIsVisible() {
        return (Boolean) page.evaluate("""
                () => {
                    const focused = document.activeElement, banner = document.getElementById('cookie-banner');
                    return focused === document.body || banner.contains(focused)
                        || focused.getBoundingClientRect().top < banner.getBoundingClientRect().top;
                }""");
    }

    private String underline(String selector) {
        return (String) page.locator(selector).evaluate("e => getComputedStyle(e).borderBottomColor");
    }
}
