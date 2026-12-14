package com.ozerouali.blog;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

abstract class BrowserTest {

    Page page;
    BrowserContext context;

    private static Chrome chrome;
    private static StaticSite server;
    private LocalOnlyNetwork network;
    private final List<String> errors = new ArrayList<>();

    @BeforeAll
    static void startBrowser() {
        server = new StaticSite(FixtureSite.get());
        chrome = new Chrome();
    }

    @AfterAll
    static void stopBrowser() {
        chrome.close();
        server.close();
    }

    @BeforeEach
    void openPage() {
        openContext(new Browser.NewContextOptions());
    }

    @AfterEach
    void closePage() {
        closeContext();
        context = null;
        assertThat(errors).as("script errors").isEmpty();
    }

    void openContext(Browser.NewContextOptions options) {
        if (context != null) {
            closeContext();
        }
        context = chrome.browser().newContext(options.setViewportSize(1280, 900));
        network = new LocalOnlyNetwork(server.url());
        context.route("**/*", network::handle);
        page = context.newPage();
        page.onPageError(errors::add);
    }

    private void closeContext() {
        network.close();
        context.close();
    }

    void visit(String address) {
        page.navigate(server.url() + address);
    }

    String base() {
        return server.url();
    }

    List<String> externalRequests() {
        return network.externalRequests();
    }

    Locator titles() {
        return page.locator(".row:visible h3");
    }
}
