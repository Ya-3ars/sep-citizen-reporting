package de.hwg.sep.cityreports;

public final class SubmissionRules {
    private SubmissionRules() {}

    public static String strip(String value) {
        int start = 0, end = value.length();
        while (start < end && Character.isWhitespace(value.codePointAt(start)))
            start += Character.charCount(value.codePointAt(start));
        while (end > start && Character.isWhitespace(value.codePointBefore(end)))
            end -= Character.charCount(value.codePointBefore(end));
        return value.substring(start, end);
    }

    public static String descriptionError(String text) {
        String value = strip(text);
        if (value.isEmpty()) return "Bitte geben Sie eine Beschreibung ein.";
        if (value.length() > 2000) return "Die Beschreibung darf höchstens 2000 Zeichen lang sein.";
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == 0 || Character.isLowSurrogate(c))
                return "Die Beschreibung enthält ungültige Zeichen.";
            if (Character.isHighSurrogate(c)
                    && (++i >= value.length() || !Character.isLowSurrogate(value.charAt(i))))
                return "Die Beschreibung enthält ungültige Zeichen.";
        }
        return null;
    }

    public static boolean definitiveRejection(int status) {
        return status >= 400 && status < 500 && status != 408 && status != 429;
    }
}
