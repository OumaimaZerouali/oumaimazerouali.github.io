package com.ozerouali.blog;

final class ReadingTime {

    private static final int WORDS_PER_MINUTE = 200;

    private ReadingTime() {
    }

    static int minutesFor(String text) {
        return Math.max(1, countWords(text) / WORDS_PER_MINUTE);
    }

    private static int countWords(String text) {
        return text.isBlank() ? 0 : text.strip().split("\\s+").length;
    }
}
