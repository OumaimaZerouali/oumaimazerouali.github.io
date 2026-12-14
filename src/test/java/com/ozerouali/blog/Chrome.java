package com.ozerouali.blog;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

import java.nio.file.Path;
import java.util.HashMap;

final class Chrome implements AutoCloseable {

    private final Playwright playwright;
    private final Browser browser;

    Chrome() {
        var environment = new HashMap<>(System.getenv());
        environment.put("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1");
        playwright = Playwright.create(new Playwright.CreateOptions().setEnv(environment));
        browser = playwright.chromium().launch(launchOptions());
    }

    Browser browser() {
        return browser;
    }

    @Override
    public void close() {
        browser.close();
        playwright.close();
    }

    private static BrowserType.LaunchOptions launchOptions() {
        var options = new BrowserType.LaunchOptions();
        var path = System.getProperty("chromium.path", System.getenv("CHROMIUM_PATH"));
        return path == null || path.isBlank() ? options.setChannel("chrome") : options.setExecutablePath(Path.of(path));
    }
}
