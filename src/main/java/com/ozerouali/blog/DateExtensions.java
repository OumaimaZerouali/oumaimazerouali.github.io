package com.ozerouali.blog;

import io.quarkiverse.roq.frontmatter.runtime.model.Site;
import io.quarkus.qute.TemplateExtension;

import java.time.Year;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@TemplateExtension
final class DateExtensions {

    private static final DateTimeFormatter DUTCH_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("nl-BE"));

    private DateExtensions() {
    }

    static String nlDate(ZonedDateTime date) {
        return DUTCH_DATE.format(date);
    }

    static String isoDay(ZonedDateTime date) {
        return DateTimeFormatter.ISO_LOCAL_DATE.format(date);
    }

    static int currentYear(Site site) {
        return Year.now().getValue();
    }
}
