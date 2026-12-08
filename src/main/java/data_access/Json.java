package data_access;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Minimal JSON helpers for the LLM strategies: escaping strings when building a request
 * body and extracting one string field from a known response shape. This is intentionally
 * not a general-purpose JSON parser and lives only in the frameworks/data-access layer.
 */
public final class Json {
  /** Matches a string field's quoted value, including escaped characters. */
  private static final Pattern STRING_FIELD = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");

  private Json() {}

  /**
   * Wraps and escapes a string as a JSON string literal.
   *
   * @param value the raw string, or null
   * @return the quoted JSON string
   */
  public static String quote(final String value) {
    final String safe = value == null ? "" : value;
    final StringBuilder builder = new StringBuilder(safe.length() + 2).append('"');
    for (int i = 0; i < safe.length(); i++) {
      final char character = safe.charAt(i);
      switch (character) {
        case '"':
          builder.append("\\\"");
          break;
        case '\\':
          builder.append("\\\\");
          break;
        case '\n':
          builder.append("\\n");
          break;
        case '\r':
          builder.append("\\r");
          break;
        case '\t':
          builder.append("\\t");
          break;
        default:
          if (character < 0x20) {
            builder.append(String.format("\\u%04x", (int) character));
          } else {
            builder.append(character);
          }
      }
    }
    return builder.append('"').toString();
  }

  /**
   * Extracts the first string value of a field in a JSON document.
   *
   * @param json the JSON text
   * @param field the field name
   * @return the unescaped value, or null when the field is absent
   */
  public static String extractString(final String json, final String field) {
    final Matcher matcher = STRING_FIELD.matcher(json);
    while (matcher.find()) {
      if (matcher.group(1).equals(field)) {
        return unescape(matcher.group(2));
      }
    }
    return null;
  }

  private static String unescape(final String value) {
    final StringBuilder builder = new StringBuilder(value.length());
    for (int i = 0; i < value.length(); i++) {
      final char character = value.charAt(i);
      if (character == '\\' && i + 1 < value.length()) {
        final char next = value.charAt(++i);
        switch (next) {
          case 'n':
            builder.append('\n');
            break;
          case 'r':
            builder.append('\r');
            break;
          case 't':
            builder.append('\t');
            break;
          case '"':
            builder.append('"');
            break;
          case '\\':
            builder.append('\\');
            break;
          case '/':
            builder.append('/');
            break;
          default:
            builder.append(next);
        }
      } else {
        builder.append(character);
      }
    }
    return builder.toString();
  }
}
