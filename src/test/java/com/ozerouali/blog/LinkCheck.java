package com.ozerouali.blog;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

final class LinkCheck {

    private static final String DOMAIN = "https://www.ozerouali.com";
    private static final Pattern REFERENCE = Pattern.compile("\\s(?:href|src)=\"([^\"]*)\"|property=\"og:image\" content=\"([^\"]*)\"");
    private static final Pattern CODE = Pattern.compile("(?s)<pre.*?</pre>|<code.*?</code>");

    private LinkCheck() {
    }

    static List<String> brokenLinks(Path site) {
        return TextFiles.withEnding(site, ".html").stream()
                .flatMap(page -> internalReferences(page).stream()
                        .filter(reference -> !SiteAddresses.exists(target(site, page, reference)))
                        .map(reference -> site.relativize(page) + " -> " + reference))
                .toList();
    }

    private static List<String> internalReferences(Path page) {
        String html = CODE.matcher(TextFiles.read(page)).replaceAll(" ");
        return REFERENCE.matcher(html).results()
                .map(LinkCheck::pathOf)
                .filter(LinkCheck::isInternal)
                .toList();
    }

    private static String pathOf(MatchResult match) {
        String reference = match.group(1) != null ? match.group(1) : match.group(2);
        return reference.replace(DOMAIN, "").split("[#?]", 2)[0];
    }

    private static boolean isInternal(String reference) {
        return !reference.isEmpty() && !reference.startsWith("//") && !reference.matches("^[a-z]+:.*");
    }

    private static Path target(Path site, Path page, String reference) {
        String decoded = URLDecoder.decode(reference.replace("+", "%2B"), StandardCharsets.UTF_8);
        return decoded.startsWith("/") ? site.resolve(decoded.substring(1)) : page.getParent().resolve(decoded);
    }
}
