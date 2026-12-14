package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.DocumentPage;
import io.quarkiverse.roq.frontmatter.runtime.model.Page;
import io.quarkiverse.roq.frontmatter.runtime.model.Site;
import io.quarkus.qute.TemplateExtension;
import io.vertx.core.json.JsonArray;

@TemplateExtension
final class SeoExtensions {

    private SeoExtensions() {
    }

    static String metaDescription(Page page) {
        String written = page.data().getString("description");
        if (written != null) {
            return written;
        }
        String text = page instanceof DocumentPage ? PlainText.of(OpeningQuote.removeFrom(page.content())) : "";
        return MetaDescription.of(text, page.site().description());
    }

    static String shareImage(Page page) {
        String path = page.data().getString("image_path", page.site().data().getString("image_path"));
        return page.site().url(path).absolute();
    }

    static String blogPostingData(DocumentPage page) {
        return StructuredData.blogPosting(new StructuredData.Article(
                page.title(), metaDescription(page), page.url().absolute(), shareImage(page),
                page.date(), page.site().title()));
    }

    static String homeData(Page page) {
        return StructuredData.home(page.site().title(), page.url().absolute(), profileAddresses(page.site()));
    }

    private static JsonArray profileAddresses(Site site) {
        return new JsonArray(ProfileExtensions.profiles(site).stream().map(Profile::url).toList());
    }
}
