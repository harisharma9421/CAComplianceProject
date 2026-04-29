package com.smartca.util;

import java.text.Normalizer;
import java.util.Locale;

public final class SlugUtil {

    private SlugUtil() {}

    public static String toSlug(String input) {
        if (input == null) return null;
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD);
        String stripped = normalized.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        String lower = stripped.toLowerCase(Locale.ROOT);
        String cleaned = lower.replaceAll("[^a-z0-9\\s-]", "");
        String dashed = cleaned.trim().replaceAll("[\\s-]+", "-");
        return dashed.replaceAll("^-|-$", "");
    }
}
