package Development.Generators;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public class GeneratorManager {
    private static GeneratorManager instance;
    private String[] nounsBank;

    private GeneratorManager() {
        InputStream resource = GeneratorManager.class.getResourceAsStream(
                "/english-nouns-capitalized.txt");
        if (resource == null) {
            throw new IllegalStateException("Missing resource: english-nouns-capitalized.txt");
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource, StandardCharsets.UTF_8))) {
            nounsBank = reader.lines()
                    .filter(noun -> !noun.isEmpty())
                    .toArray(String[]::new);
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Failed to read english-nouns-capitalized.txt", exception);
        }
    }

    public static GeneratorManager getInstance() {
        if (instance == null) {
            instance = new GeneratorManager();
        }
        return instance;
    }

    public String[] getNounsBank() {
        return nounsBank;
    }

    public String generateRandomNoun() {
        if (nounsBank.length == 0) {
            return ""; // Return empty string if the nouns bank is empty
        }
        int randomIndex = (int) (Math.random() * nounsBank.length);
        return nounsBank[randomIndex];
    }

    public String generateRandomNoun(int count, String delimiter) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < count; i++) {
            result.append(generateRandomNoun()).append(delimiter);
        }
        return result.toString().trim();
    }

    public String generateRandomNoun(int count) {
        return generateRandomNoun(count, "");
    }
}
