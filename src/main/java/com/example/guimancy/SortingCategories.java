package com.example.guimancy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SortingCategories {

    private SortingCategories() {
    }

    public static List<SortingCategory> getAll() {

        List<SortingCategory> categories =
                new ArrayList<>(SortingCategory.DEFAULT_ORDER);

        Set<String> usedIds = new HashSet<>();

        for (SortingCategory category : categories) {
            usedIds.add(category.id());
        }

        for (String definition : Config.CUSTOM_CATEGORIES.get()) {

            if (!isValidCustomCategoryDefinition(definition)) {
                continue;
            }

            int separator = definition.indexOf('=');

            String id = definition.substring(0, separator).trim();

            String displayName =
                    definition.substring(separator + 1).trim();

            if (usedIds.add(id)) {
                categories.add(new SortingCategory(id, displayName));
            }
        }

        return List.copyOf(categories);
    }


    public static SortingCategory findById(String id) {

        if (id == null) {
            return null;
        }

        SortingCategory cached = Config.getCachedCategoryById(id);
        if (cached != null) {
            return cached;
        }

        // During early config initialization the cache may not yet be built.
        for (SortingCategory category : getAll()) {
            if (category.id().equals(id)) {
                return category;
            }
        }

        return null;
    }


    public static boolean isValidCategoryId(Object value) {

        return value instanceof String id
                && id.matches("[a-z][a-z0-9_]{0,63}");
    }


    public static boolean isValidCustomCategoryDefinition(Object value) {

        if (!(value instanceof String definition)) {
            return false;
        }

        int separator = definition.indexOf('=');

        if (separator <= 0
                || separator != definition.lastIndexOf('=')) {
            return false;
        }

        String id = definition.substring(0, separator).trim();

        String displayName =
                definition.substring(separator + 1).trim();

        if (!isValidCategoryId(id)
                || displayName.isEmpty()
                || displayName.length() > 64) {
            return false;
        }

        return SortingCategory.DEFAULT_ORDER.stream()
                .noneMatch(category -> category.id().equals(id));
    }
}