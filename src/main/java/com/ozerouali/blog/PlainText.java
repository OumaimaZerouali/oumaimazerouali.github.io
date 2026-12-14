package com.ozerouali.blog;

import java.util.regex.Pattern;

final class PlainText {

    private static final Pattern CODE_BLOCK = Pattern.compile("(?s)<pre[ >].*?</pre>");
    private static final Pattern TAG = Pattern.compile("<[^>]+>");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    private PlainText() {
    }

    static String of(String html) {
        return collapseWhitespace(decodeEntities(removeTags(removeCodeBlocks(html))));
    }

    private static String removeCodeBlocks(String html) {
        return CODE_BLOCK.matcher(html).replaceAll(" ");
    }

    private static String removeTags(String html) {
        return TAG.matcher(html).replaceAll(" ");
    }

    private static String decodeEntities(String text) {
        return text.replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&amp;", "&");
    }

    private static String collapseWhitespace(String text) {
        return WHITESPACE.matcher(text).replaceAll(" ").strip();
    }
}
