package com.ozerouali.blog;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

final class SiteAddresses {

    private static final Pattern SITEMAP_ENTRY = Pattern.compile("<loc>\\s*([^<]+?)\\s*</loc>");

    private SiteAddresses() {
    }

    static boolean exists(Path target) {
        return Files.isRegularFile(target) || Files.isRegularFile(target.resolve("index.html"));
    }

    static List<String> missing(Path site, List<String> addresses) {
        return addresses.stream()
                .filter(address -> !exists(site.resolve(address.substring(1))))
                .toList();
    }

    static List<String> inSitemap(String sitemap) {
        return SITEMAP_ENTRY.matcher(sitemap).results()
                .map(match -> URI.create(match.group(1)).getPath())
                .toList();
    }
}
