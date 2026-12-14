package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.DocumentPage;
import io.quarkiverse.roq.frontmatter.runtime.model.RoqCollection;
import io.quarkus.qute.TemplateExtension;

@TemplateExtension
final class PostOrderExtensions {

    private PostOrderExtensions() {
    }

    static String issueNumber(DocumentPage page) {
        return String.format("%02d", blogPosts(page).size() - positionOf(page));
    }

    static DocumentPage olderPost(DocumentPage page) {
        var posts = blogPosts(page);
        int older = positionOf(page) + 1;
        return older < posts.size() ? posts.get(older) : null;
    }

    private static RoqCollection blogPosts(DocumentPage page) {
        return page.site().collections().get("blog");
    }

    private static int positionOf(DocumentPage page) {
        var posts = blogPosts(page);
        for (int position = 0; position < posts.size(); position++) {
            if (posts.get(position).id().equals(page.id())) {
                return position;
            }
        }
        throw new IllegalStateException("Not a blog post: " + page.id());
    }
}
