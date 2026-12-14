package com.ozerouali.blog;

final class MetaDescription {

    static final int MAX_LENGTH = 160;
    private static final String ELLIPSIS = "...";

    private MetaDescription() {
    }

    static String of(String text, String fallback) {
        return text.isBlank() ? fallback : shortened(text);
    }

    private static String shortened(String text) {
        if (text.length() <= MAX_LENGTH) {
            return text;
        }
        return text.substring(0, endOfLastWholeWord(text)) + ELLIPSIS;
    }

    private static int endOfLastWholeWord(String text) {
        int limit = MAX_LENGTH - ELLIPSIS.length();
        int lastSpace = text.lastIndexOf(' ', limit);
        return lastSpace > 0 ? lastSpace : limit;
    }
}
