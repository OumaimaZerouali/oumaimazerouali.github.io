package com.ozerouali.blog;

import com.microsoft.playwright.Route;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

final class LocalOnlyNetwork {

    private final String testBlog;
    private final List<String> external = new ArrayList<>();
    private boolean closed;

    LocalOnlyNetwork(String testBlog) {
        this.testBlog = testBlog;
    }

    void handle(Route route) {
        if (closed) {
            return;
        }
        String url = route.request().url();
        var address = URI.create(url.split("[?#]")[0]);
        switch (address.getHost()) {
            case "localhost" -> route.resume();
            case "www.ozerouali.com" -> serveFromTestBlog(route, address.getPath());
            default -> block(route, url);
        }
    }

    void close() {
        closed = true;
    }

    List<String> externalRequests() {
        return external;
    }

    private void serveFromTestBlog(Route route, String path) {
        var response = route.fetch(new Route.FetchOptions().setUrl(testBlog + path));
        route.fulfill(new Route.FulfillOptions().setResponse(response));
    }

    private void block(Route route, String url) {
        external.add(url);
        route.abort();
    }
}
