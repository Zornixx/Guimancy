package com.example.guimancy;

import java.util.Optional;

/** Pure string parsing helpers for the user-editable category rules. */
public final class ConfigRuleParser {

    private ConfigRuleParser() {
    }

    public record Rule(String identifier, String categoryId) {
    }

    public static Optional<Rule> parseIdentifierRule(String entry) {
        if (entry == null) {
            return Optional.empty();
        }

        int separator = entry.indexOf('=');
        if (separator <= 0 || separator != entry.lastIndexOf('=')) {
            return Optional.empty();
        }

        String identifier = entry.substring(0, separator).trim();
        String categoryId = entry.substring(separator + 1).trim();
        if (identifier.isEmpty() || categoryId.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new Rule(identifier, categoryId));
    }

    public static Optional<Rule> parseNamespaceRule(String entry) {
        Optional<Rule> parsed = parseIdentifierRule(entry);
        if (parsed.isEmpty()) {
            return Optional.empty();
        }

        Rule rule = parsed.get();
        if (rule.identifier().contains(":")) {
            return Optional.empty();
        }
        return Optional.of(rule);
    }
}
