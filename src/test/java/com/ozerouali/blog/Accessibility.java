package com.ozerouali.blog;

import com.deque.html.axecore.playwright.AxeBuilder;
import com.deque.html.axecore.results.Rule;
import com.microsoft.playwright.Page;

import java.util.List;

final class Accessibility {

    private static final List<String> WCAG = List.of("wcag2a", "wcag2aa", "wcag21a", "wcag21aa", "wcag22aa");

    private Accessibility() {
    }

    static List<String> violations(Page page) {
        openCollapsedParts(page);
        return new AxeBuilder(page)
                .withTags(WCAG)
                .exclude(".ghost-number")
                .analyze()
                .getViolations().stream()
                .map(Accessibility::describe)
                .toList();
    }

    private static void openCollapsedParts(Page page) {
        page.evaluate("() => document.querySelectorAll('details').forEach(d => d.open = true)");
    }

    private static String describe(Rule violation) {
        var where = violation.getNodes().stream().limit(3).map(node -> String.valueOf(node.getTarget())).toList();
        return violation.getId() + ": " + violation.getHelp() + " " + where;
    }
}
