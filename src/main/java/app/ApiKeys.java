package app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Finds API keys without storing them in the code. A key is read from an environment variable, or, if that is
 * not set, from a {@code .env} file in the folder the app runs from. The {@code .env} file is in .gitignore so
 * keys never reach GitHub.
 */
public final class ApiKeys {
    /** Name of the environment variable (and .env entry) holding the Geoapify key. */
    public static final String GEOAPIFY = "GEOAPIFY_API_KEY";

    private static final Path ENV_FILE = Paths.get(".env");

    private ApiKeys() {
    }

    /**
     * Returns an API key.
     * @param name the variable name, such as {@link #GEOAPIFY}
     * @return the key, or null if it is set in neither place
     */
    public static String get(String name) {
        String value = System.getenv(name);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }
        return readEnvFile(ENV_FILE, name);
    }

    /**
     * Reads one variable from a .env file with lines like {@code NAME=value}. Blank lines and lines starting
     * with # are skipped, and quotes around the value are removed.
     * @param envFile the file to read
     * @param name the variable to look for
     * @return the value, or null if the file or variable is missing
     */
    static String readEnvFile(Path envFile, String name) {
        if (!Files.isRegularFile(envFile)) {
            return null;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
        }
        catch (IOException e) {
            return null;
        }
        for (String line : lines) {
            String trimmed = line.trim();
            int equals = trimmed.indexOf('=');
            if (trimmed.startsWith("#") || equals < 0) {
                continue;
            }
            if (trimmed.substring(0, equals).trim().equals(name)) {
                String value = unquote(trimmed.substring(equals + 1).trim());
                return value.isEmpty() ? null : value;
            }
        }
        return null;
    }

    private static String unquote(String value) {
        boolean quoted = value.length() >= 2
                && (value.startsWith("\"") && value.endsWith("\"") || value.startsWith("'") && value.endsWith("'"));
        return quoted ? value.substring(1, value.length() - 1) : value;
    }
}
