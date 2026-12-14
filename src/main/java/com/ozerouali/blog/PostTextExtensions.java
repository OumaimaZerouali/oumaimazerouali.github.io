package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.Page;
import io.quarkus.qute.TemplateExtension;

@TemplateExtension
final class PostTextExtensions {

    private PostTextExtensions() {
    }

    static int readingMinutes(Page page) {
        return ReadingTime.minutesFor(PlainText.of(page.content()));
    }

    static String summary(Page page) {
        return Summary.of(PlainText.of(page.content()));
    }
}
