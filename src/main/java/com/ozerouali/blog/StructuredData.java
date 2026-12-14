package com.ozerouali.blog;

import io.vertx.core.json.JsonArray;
import io.vertx.core.json.JsonObject;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

final class StructuredData {

    private static final String CONTEXT = "https://schema.org";

    private StructuredData() {
    }

    static String blogPosting(Article article) {
        String published = DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(article.date());
        return embeddable(new JsonObject()
                .put("@context", CONTEXT)
                .put("@type", "BlogPosting")
                .put("headline", article.title())
                .put("description", article.description())
                .put("image", article.image())
                .put("datePublished", published)
                .put("dateModified", published)
                .put("mainEntityOfPage", new JsonObject().put("@type", "WebPage").put("@id", article.url()))
                .put("author", named("Person", article.siteName()))
                .put("publisher", named("Organization", article.siteName())));
    }

    static String home(String siteName, String url, JsonArray profiles) {
        String owner = url + "#owner";
        return embeddable(new JsonObject()
                .put("@context", CONTEXT)
                .put("@graph", new JsonArray()
                        .add(website(siteName, url, owner))
                        .add(person(siteName, url, profiles).put("@id", owner))));
    }

    private static JsonObject website(String name, String url, String owner) {
        return named("WebSite", name)
                .put("url", url)
                .put("publisher", new JsonObject().put("@id", owner));
    }

    private static JsonObject person(String name, String url, JsonArray profiles) {
        return named("Person", name)
                .put("url", url)
                .put("sameAs", profiles);
    }

    private static JsonObject named(String type, String name) {
        return new JsonObject().put("@type", type).put("name", name);
    }

    private static String embeddable(JsonObject data) {
        return data.encode().replace("<", "\\u003c");
    }

    record Article(String title, String description, String url, String image, ZonedDateTime date, String siteName) {
    }
}
