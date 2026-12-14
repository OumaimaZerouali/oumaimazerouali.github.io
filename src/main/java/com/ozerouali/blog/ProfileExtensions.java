package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.Site;
import io.quarkus.qute.TemplateExtension;
import io.vertx.core.json.JsonObject;

import java.util.List;

@TemplateExtension
final class ProfileExtensions {

    private ProfileExtensions() {
    }

    static List<Profile> profiles(Site site) {
        return site.data().getJsonArray("socials").stream()
                .map(JsonObject.class::cast)
                .map(ProfileExtensions::profile)
                .toList();
    }

    private static Profile profile(JsonObject social) {
        return new Profile(social.getString("name"), social.getString("url"));
    }
}
