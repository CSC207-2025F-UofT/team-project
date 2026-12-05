package data_access;

import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns the rescue's description into readable text for the About section. */
final class RescueGroupsDescription {
    private static final Pattern ENTITY = Pattern.compile(
            "&(#(?:[xX][0-9a-fA-F]+|[0-9]+)|[a-zA-Z][a-zA-Z0-9]*);|&nbsp\\b(?!;)");
    private static final Pattern URL = Pattern.compile("(?i)(?:https?://|www\\.)[^\\s<>()]+");
    // The undefined Windows-1252 bytes also occur as literal C1 controls in imported descriptions.
    private static final String WINDOWS_1252 = "€\u0081‚ƒ„…†‡ˆ‰Š‹Œ\u008DŽ\u008F"
            + "\u0090‘’“”•–—˜™š›œ\u009DžŸ";
    private static final String CONTINUATION = "[\\x80-\\xBF" + Pattern.quote(WINDOWS_1252) + "]";
    private static final Pattern MISDECODED_UTF8 = Pattern.compile("[\\xC2-\\xDF]" + CONTINUATION
            + "|[\\xE0-\\xEF]" + CONTINUATION + "{2}|[\\xF0-\\xF4]" + CONTINUATION + "{3}");
    private static final String TAG_END = "(?:\"[^\"]*\"|'[^']*'|[^'\">])*>";
    private static final Pattern HTML_BREAK = Pattern.compile(
            "</?(?:br|p)(?=[\\s/>])" + TAG_END, Pattern.CASE_INSENSITIVE);
    private static final Pattern HTML_TAG = Pattern.compile("<!--.*?-->|<(?:(?:!doctype)|/?[a-z][a-z0-9:-]*)\\b"
            + TAG_END, Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
    private static final Pattern EMOJI = Pattern.compile(
            "[0-9#*]\\uFE0F?\\u20E3|[\\x{1F000}-\\x{1FAFF}\\u2600-\\u27BF\\u231A\\u231B\\u23E9-\\u23FA"
                    + "\\u24C2\\u25AA\\u25AB\\u25B6\\u25C0\\u25FB-\\u25FE\\u2934\\u2935"
                    + "\\u2B05-\\u2B07\\u2B1B\\u2B1C\\u2B50\\u2B55\\u3030\\u303D\\u3297\\u3299]"
                    + "|[©®™\\u203C\\u2049\\u2139\\u2194-\\u2199\\u21A9\\u21AA]\\uFE0F");
    private static final Map<String, String> NAMED_ENTITIES = Map.ofEntries(
            Map.entry("amp", "&"), Map.entry("nbsp", " "), Map.entry("quot", "\""), Map.entry("apos", "'"),
            Map.entry("lt", "<"), Map.entry("gt", ">"), Map.entry("rsquo", "’"), Map.entry("lsquo", "‘"),
            Map.entry("ldquo", "“"), Map.entry("rdquo", "”"), Map.entry("ndash", "–"), Map.entry("mdash", "—"),
            Map.entry("hellip", "…"), Map.entry("bull", "•"), Map.entry("eacute", "é"));

    private RescueGroupsDescription() {
    }

    static String clean(String description) {
        final String decoded = repairEncoding(decode(decode(description)));
        final String withBreaks = HTML_BREAK.matcher(decoded).replaceAll("\n");
        final String plain = HTML_TAG.matcher(withBreaks).replaceAll("");
        final String withoutErrors = plain.replaceAll("\\uFFFD|\\?{2,}", "");
        final String withoutLinks = URL.matcher(EMOJI.matcher(withoutErrors).replaceAll("")).replaceAll("");
        // Restore breaks where the feed joins sentences without a space.
        return normalizeWhitespace(withoutLinks.replaceAll("(?<=[a-z0-9][.!?])(?=[A-Z])", "\n"));
    }

    static String cleanName(String name) {
        final String decoded = repairEncoding(decode(decode(name)));
        return normalizeWhitespace(URL.matcher(decoded).replaceAll("").replace("\uFFFD", ""));
    }

    private static String normalizeWhitespace(String text) {
        return text.replaceAll("\\r\\n?|[\\u2028\\u2029]", "\n")
                .replaceAll("[\\p{Cc}\\p{Cf}&&[^\\n\\t]]|[\\u034F\\uFE00-\\uFE0F]", "")
                .replaceAll("\\h+", " ")
                .replaceAll("(?m)^ +| +$", "")
                .replaceAll("\\n{3,}", "\n\n")
                .strip();
    }

    private static String decode(String text) {
        return ENTITY.matcher(text).replaceAll(match ->
                match.group(1) == null ? " " : Matcher.quoteReplacement(replacement(match.group(1))));
    }

    private static String repairEncoding(String text) {
        String current = text;
        for (int pass = 0; pass < 3; pass++) {
            final String repaired = MISDECODED_UTF8.matcher(current).replaceAll(match ->
                    Matcher.quoteReplacement(decodeUtf8(match.group())));
            if (repaired.equals(current)) {
                break;
            }
            current = repaired;
        }
        return current;
    }

    private static String decodeUtf8(String original) {
        final byte[] bytes = new byte[original.length()];
        for (int index = 0; index < bytes.length; index++) {
            final char character = original.charAt(index);
            final int mapped = WINDOWS_1252.indexOf(character);
            bytes[index] = (byte) (mapped < 0 ? character : 0x80 + mapped);
        }
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException exception) {
            return original;
        }
    }

    private static String replacement(String entity) {
        if (entity.charAt(0) != '#') {
            return NAMED_ENTITIES.getOrDefault(entity, "&" + entity + ";");
        }
        final boolean hex = entity.startsWith("#x") || entity.startsWith("#X");
        try {
            final int value = Integer.parseInt(entity.substring(hex ? 2 : 1), hex ? 16 : 10);
            if (value >= 0x80 && value <= 0x9F) {
                return String.valueOf(WINDOWS_1252.charAt(value - 0x80));
            }
            if (Character.isValidCodePoint(value) && (value < 0xD800 || value > 0xDFFF)) {
                return new String(Character.toChars(value));
            }
        } catch (NumberFormatException exception) {
            // An invalid character reference is kept as text.
        }
        return "&" + entity + ";";
    }
}
