package com.airline.flight;

import java.text.Normalizer;
import java.util.Locale;

/* Normalizes place names that are stored on airports or used in route searches. */
public final class LocationNormalizer {
    private static final String PLACE_PATTERN =
            "\\p{L}[\\p{L}\\p{M}]*(?:[\\s.,'-]+\\p{L}[\\p{L}\\p{M}]*)*\\.?";

    private LocationNormalizer() {
    }

    public static String normalizeCity(String city) {
        return normalizePlaceName(city, "Airport city");
    }

    public static String normalizeCountry(String country) {
        String normalized = normalizePlaceName(country, "Country");
        return switch (normalized.toLowerCase(Locale.ROOT)) {
            case "egy", "eg", "egypt" -> "Egypt";
            case "uae", "ae", "united arab emirates" -> "United Arab Emirates";
            case "usa", "us", "united states", "united states of america" -> "United States";
            case "uk", "gb", "united kingdom" -> "United Kingdom";
            default -> normalized;
        };
    }

    /** Key used for exact route matching; preserves punctuation but ignores case and extra spaces. */
    public static String normalizeSearchText(String text) {
        if (text == null) {
            return null;
        }
        return Normalizer.normalize(text.trim().replaceAll("\\s+", " "), Normalizer.Form.NFC)
                .toLowerCase(Locale.ROOT);
    }

    private static String normalizePlaceName(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }

        String normalized = Normalizer.normalize(value.trim().replaceAll("\\s+", " "), Normalizer.Form.NFC);
        long letterCount = normalized.codePoints().filter(Character::isLetter).count();
        if (letterCount < 2) {
            throw new IllegalArgumentException(fieldName + " must contain at least two letters.");
        }
        if (!normalized.matches(PLACE_PATTERN)) {
            throw new IllegalArgumentException(fieldName
                    + " may contain letters, spaces, apostrophes, hyphens, commas, and periods only.");
        }

        return toTitleCase(normalized);
    }

    private static String toTitleCase(String value) {
        StringBuilder result = new StringBuilder(value.length());
        boolean capitalizeNextLetter = true;
        for (int offset = 0; offset < value.length();) {
            int codePoint = value.codePointAt(offset);
            offset += Character.charCount(codePoint);

            if (Character.isLetter(codePoint)) {
                result.appendCodePoint(capitalizeNextLetter
                        ? Character.toTitleCase(codePoint)
                        : Character.toLowerCase(codePoint));
                capitalizeNextLetter = false;
            } else {
                result.appendCodePoint(codePoint);
                capitalizeNextLetter = Character.isWhitespace(codePoint)
                        || codePoint == '.' || codePoint == ',' || codePoint == '\'' || codePoint == '-';
            }
        }
        return result.toString();
    }
}
