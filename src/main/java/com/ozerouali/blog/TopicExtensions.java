package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.Page;
import io.quarkiverse.roq.frontmatter.runtime.model.RoqCollection;
import io.quarkus.qute.TemplateExtension;

import java.util.List;

@TemplateExtension
final class TopicExtensions {

    private TopicExtensions() {
    }

    static List<String> topics(RoqCollection posts) {
        return Topics.inUse(posts.stream().flatMap(post -> topicsOf(post).stream()).toList());
    }

    static String topicLabel(Page post) {
        return String.join(" · ", topicsOf(post));
    }

    static String topicKeys(Page post) {
        return String.join(" ", topicsOf(post));
    }

    private static List<String> topicsOf(Page post) {
        return Topics.of(post.data().getString("topic"), post.data().getString("extra_topic"));
    }
}
