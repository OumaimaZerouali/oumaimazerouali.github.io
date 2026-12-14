package com.ozerouali.blog;

import java.util.regex.Pattern;

final class OpeningQuote {

    private static final Pattern LEADING_QUOTES =
            Pattern.compile("(?s)^\\s*(<blockquote[ >].*?</blockquote>\\s*)+");

    private OpeningQuote() {
    }

    static String removeFrom(String html) {
        return LEADING_QUOTES.matcher(html).replaceFirst("");
    }
}
