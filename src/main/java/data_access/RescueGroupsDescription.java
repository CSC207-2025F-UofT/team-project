package data_access;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns the rescue's description into readable text for the About section. */
final class RescueGroupsDescription {
    private static final Pattern ENTITY = Pattern.compile("&(#(?:[xX][0-9a-fA-F]+|[0-9]+)|[a-zA-Z][a-zA-Z0-9]*);");
    private static final Pattern URL = Pattern.compile("(?i)(?:https?://|www\\.)[^\\s<>()]+");
    private static final String CONTINUATION = "[\\x80-\\xBF]";
    private static final Pattern MISDECODED_UTF8 = Pattern.compile("[\\xC2-\\xDF]" + CONTINUATION
            + "|[\\xE0-\\xEF]" + CONTINUATION + "{2}|[\\xF0-\\xF4]" + CONTINUATION + "{3}");
    private static final Map<String, String> NAMED_ENTITIES = Map.ofEntries(
            Map.entry("amp", "&"), Map.entry("nbsp", " "), Map.entry("quot", "\""), Map.entry("apos", "'"),
            Map.entry("lt", "<"), Map.entry("gt", ">"), Map.entry("rsquo", "’"), Map.entry("lsquo", "‘"),
            Map.entry("ldquo", "“"), Map.entry("rdquo", "”"), Map.entry("ndash", "–"), Map.entry("mdash", "—"),
            Map.entry("hellip", "…"), Map.entry("bull", "•"), Map.entry("eacute", "é"));

    private RescueGroupsDescription() {
    }

    static String clean(String description) {
        final String decoded = repairEncoding(decode(decode(description)));
        return URL.matcher(decoded).replaceAll("")
                .replaceAll("[\\p{Cc}&&[^\\r\\n\\t]]|[\\u200B\\uFEFF\\uFFFD]", "")
                .replaceAll("\\R", "\n")
                // RescueGroups drops some line breaks, leaving "Meet Lucifer!Lucifer is ...".
                .replaceAll("(?<=[a-z0-9][.!?])(?=[A-Z])", "\n")
                .replaceAll("\\h+", " ")
                .replaceAll("(?m)^ +| +$", "")
                .replaceAll("\\n{3,}", "\n\n")
                .strip();
    }

    private static String decode(String text) {
        return ENTITY.matcher(text).replaceAll(match -> Matcher.quoteReplacement(replacement(match.group(1))));
    }

    private static String repairEncoding(String text) {
        return MISDECODED_UTF8.matcher(text).replaceAll(match -> {
            final String original = match.group();
            final String repaired = new String(original.getBytes(StandardCharsets.ISO_8859_1),
                    StandardCharsets.UTF_8);
            return Matcher.quoteReplacement(repaired.indexOf('\uFFFD') < 0 ? repaired : original);
        });
    }

    private static String replacement(String entity) {
        if (entity.charAt(0) != '#') {
            return NAMED_ENTITIES.getOrDefault(entity, "&" + entity + ";");
        }
        final boolean hex = entity.startsWith("#x") || entity.startsWith("#X");
        try {
            final int value = Integer.parseInt(entity.substring(hex ? 2 : 1), hex ? 16 : 10);
            if (Character.isValidCodePoint(value) && (value < 0xD800 || value > 0xDFFF)
                    && (!Character.isISOControl(value) || Character.isWhitespace(value))) {
                return new String(Character.toChars(value));
            }
        } catch (NumberFormatException exception) {
            // An invalid character reference is kept as text.
        }
        return "&" + entity + ";";
    }
}
