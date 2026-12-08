package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads configuration from real environment variables first, then from a local
 * {@code .env} file in the working directory. The {@code .env} file is git-ignored and
 * only holds secrets such as API keys. This is a tiny dependency-free loader.
 */
public final class EnvLoader {
  /** Lazily parsed contents of the .env file. */
  private static Map<String, String> dotenv;

  private EnvLoader() {}

  /**
   * Returns the value for a key, preferring a real environment variable.
   *
   * @param key the variable name
   * @return the value, or null when it is unset or blank
   */
  public static String get(final String key) {
    final String environmentValue = System.getenv(key);
    if (environmentValue != null && !environmentValue.isEmpty()) {
      return environmentValue;
    }
    return loadDotenv().get(key);
  }

  /**
   * @param key the variable name
   * @return true when a non-blank value is available
   */
  public static boolean has(final String key) {
    final String value = get(key);
    return value != null && !value.isEmpty();
  }

  private static synchronized Map<String, String> loadDotenv() {
    if (dotenv != null) {
      return dotenv;
    }
    final Map<String, String> map = new HashMap<>();
    final Path path = Paths.get(".env");
    if (Files.isRegularFile(path)) {
      try {
        for (String line : Files.readAllLines(path)) {
          parseLine(line, map);
        }
      } catch (IOException ignored) {
        // A missing or unreadable .env is fine: callers fall back to environment variables.
      }
    }
    dotenv = map;
    return dotenv;
  }

  private static void parseLine(final String raw, final Map<String, String> map) {
    final String line = raw.trim();
    if (line.isEmpty() || line.startsWith("#")) {
      return;
    }
    final int equals = line.indexOf('=');
    if (equals <= 0) {
      return;
    }
    final String key = line.substring(0, equals).trim();
    String value = line.substring(equals + 1).trim();
    if (value.length() >= 2
        && ((value.startsWith("\"") && value.endsWith("\""))
            || (value.startsWith("'") && value.endsWith("'")))) {
      value = value.substring(1, value.length() - 1);
    }
    map.put(key, value);
  }
}
