package com.ozerouali.blog;

final class Summary {

    static final int MAX_LENGTH = 180;

    private Summary() {
    }

    static String of(String text) {
        if (text.length() <= MAX_LENGTH) {
            return text;
        }
        return text.substring(0, endOfLastWholeWord(text)) + "...";
    }

    private static int endOfLastWholeWord(String text) {
        int lastSpace = text.lastIndexOf(' ', MAX_LENGTH);
        return lastSpace > 0 ? lastSpace : MAX_LENGTH;
    }
}
