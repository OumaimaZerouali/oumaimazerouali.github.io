package com.ozerouali.blog;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class UC006PublishPostIT {

    private static final Path SITE = Path.of("target/roq");
    private static final Path WORKFLOW = Path.of(".github/workflows/pages.yml");

    @Test
    @UseCase(id = "UC-006")
    void givenNewPost_whenGenerate_thenItIsAtItsAddress() {
        Path post = FixtureSite.get().resolve(TestPosts.address(10).substring(1));

        assertThat(post.resolve("index.html")).exists();
    }

    @Test
    @UseCase(id = "UC-006")
    void givenWorkflow_whenPush_thenTestsAndDeploys() {
        assertThat(TextFiles.read(WORKFLOW))
                .contains("push:", "./mvnw -B verify", "path: target/roq", "actions/deploy-pages");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1")
    void givenWorkflow_whenACheckFails_thenNothingIsDeployed() {
        assertThat(TextFiles.read(WORKFLOW)).contains("needs: build").doesNotContain("continue-on-error", "if: always()");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A2", businessRules = "BR-003")
    void givenFuturePost_whenGenerate_thenLeavesItOut() {
        Path site = FixtureSite.get();

        assertThat(site.resolve("nl/2099/01/01/post-99/index.html")).doesNotExist();
        assertThat(TextFiles.read(site.resolve("sitemap.xml"))).doesNotContain("post-99");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A2", businessRules = "BR-003")
    void givenWorkflow_whenADayPasses_thenBuildsAgain() {
        assertThat(TextFiles.read(WORKFLOW)).contains("schedule:", "cron:");
    }

    @Test
    @UseCase(id = "UC-006", businessRules = "BR-002")
    void givenTheRealSite_whenBrokenLinks_thenFindsNone() {
        assertThat(LinkCheck.brokenLinks(SITE)).isEmpty();
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-002")
    void givenLinkToNothing_whenBrokenLinks_thenReportsIt(@TempDir Path site) throws IOException {
        Files.writeString(site.resolve("index.html"),
                "<a href=\"/weg/\">x</a> <img src=\"https://www.ozerouali.com/assets/weg.png\"> <a href=\"https://jcast.dev\">ok</a>");

        assertThat(LinkCheck.brokenLinks(site)).containsExactly("index.html -> /weg/", "index.html -> /assets/weg.png");
    }

    @Test
    @UseCase(id = "UC-006", scenario = "A1", businessRules = "BR-002")
    void givenSitemapWithUnknownAddress_whenMissing_thenReportsIt(@TempDir Path site) throws IOException {
        Files.writeString(site.resolve("index.html"), "home");
        var online = SiteAddresses.inSitemap(
                "<urlset><url><loc>https://old.example/</loc></url><url><loc>https://old.example/nl/a/</loc></url></urlset>");

        assertThat(SiteAddresses.missing(site, online)).containsExactly("/nl/a/");
    }

    @Test
    @UseCase(id = "UC-006", businessRules = "BR-002")
    @EnabledIfSystemProperty(named = "live.check", matches = "true")
    void givenOnlineAddresses_whenMissing_thenNoneDisappears() throws Exception {
        String url = System.getProperty("live.sitemap", "https://www.ozerouali.com/sitemap.xml");

        var response = LiveSite.fetch(url);

        assertThat(response.statusCode()).as("status of " + url).isEqualTo(200);
        assertThat(SiteAddresses.missing(SITE, stillWanted(SiteAddresses.inSitemap(response.body()), url)))
                .as("online now but not in the new blog; removed on purpose? add to removed-addresses.txt")
                .isEmpty();
    }

    private static List<String> stillWanted(List<String> online, String url) {
        assertThat(online).as("addresses in " + url).isNotEmpty();
        var removed = TextFiles.entries(Path.of("src/test/resources/removed-addresses.txt"));
        return online.stream().filter(path -> !removed.contains(path)).toList();
    }
}
