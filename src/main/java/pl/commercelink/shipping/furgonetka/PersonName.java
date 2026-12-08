package pl.commercelink.shipping.furgonetka;

import java.text.Normalizer;

/**
 * Furgonetka refuses an address whose name holds anything but letters ("Imię i nazwisko może składać się tylko z
 * liter", code notAlpha): digits, most punctuation, and a letter typed as a base letter plus a combining accent, which
 * looks the same on screen. Checked against its sandbox: letters of any alphabet, spaces, hyphens, apostrophes and dots
 * pass. The name is brought to that form only in what is sent; the order keeps what the customer gave.
 */
final class PersonName {

    private PersonName() {
    }

    /**
     * The name to send with an address. Furgonetka wants a full name (at least two words, six characters) even next
     * to a company, and takes a company alone; so a name that is not one gives way to the company when there is one.
     */
    static String forAddress(String name, String company) {
        String cleaned = clean(name);
        boolean hasCompany = company != null && !company.isBlank();
        return cleaned != null && hasCompany && !isFull(cleaned) ? null : cleaned;
    }

    private static boolean isFull(String name) {
        return name.length() >= 6 && name.indexOf(' ') > 0;
    }

    static String clean(String name) {
        if (name == null) {
            return null;
        }
        // composed first: "o" + U+0301 becomes "ó"; an accent left over has no composed form and is dropped below
        String composed = Normalizer.normalize(name, Normalizer.Form.NFC);
        StringBuilder cleaned = new StringBuilder(composed.length());
        composed.codePoints().forEach(c -> {
            if (Character.isLetter(c) || c == '.' || c == '\'') {
                cleaned.appendCodePoint(c);
            } else if (c == '’' || c == '`') {
                cleaned.append('\'');
            } else if (Character.getType(c) == Character.DASH_PUNCTUATION) {
                cleaned.append('-');
            } else if (!isDropped(c)) {
                cleaned.append(' ');
            }
        });
        String result = cleaned.toString().trim().replaceAll(" {2,}", " ");
        return result.isEmpty() ? null : result;
    }

    /** Removed without leaving a gap, so "Kowalski2" and a name with an invisible character stay one word. */
    private static boolean isDropped(int c) {
        return switch (Character.getType(c)) {
            case Character.DECIMAL_DIGIT_NUMBER, Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK,
                 Character.ENCLOSING_MARK, Character.FORMAT, Character.CONTROL -> !Character.isWhitespace(c);
            default -> false;
        };
    }
}
