package data_access;

import use_case.favorite_recipe.FavoriteRecipeDataAccessInterface;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileFavoriteDataAccessObject
        implements FavoriteRecipeDataAccessInterface {

    private final Path file = Paths.get("favorites.properties");

    private Map<String, String> favorites =
            new LinkedHashMap<>();

    private boolean loaded = false;

    private void load() {

        if (loaded) {
            return;
        }

        Properties properties = new Properties();

        if (Files.exists(file)) {
            try (InputStream input =
                         Files.newInputStream(file)) {

                properties.load(input);

                for (String id : properties.stringPropertyNames()) {
                    favorites.put(id, properties.getProperty(id));
                }

            } catch (IOException e) {
                throw new IllegalStateException(
                        "Unable to load favorites.", e);
            }
        }

        loaded = true;
    }

    @Override
    public boolean exists(String recipeId) {
        load();
        return favorites.containsKey(recipeId);
    }

    @Override
    public void save(String recipeId, String recipeName) {

        load();

        Map<String, String> updated =
                new LinkedHashMap<>(favorites);

        updated.put(recipeId, recipeName);

        writeToFile(updated);
        favorites = updated;
    }

    @Override
    public void remove(String recipeId) {

        load();

        Map<String, String> updated =
                new LinkedHashMap<>(favorites);

        updated.remove(recipeId);

        writeToFile(updated);
        favorites = updated;
    }

    @Override
    public Map<String, String> getAll() {

        load();
        return new LinkedHashMap<>(favorites);
    }

    private void writeToFile(Map<String, String> data) {

        Properties properties = new Properties();
        properties.putAll(data);

        Path temporaryFile = null;

        try {
            temporaryFile = Files.createTempFile(
                    file.toAbsolutePath().getParent(),
                    "favorites-", ".tmp");

            try (OutputStream output =
                         Files.newOutputStream(temporaryFile)) {
                properties.store(output, "Favorite Recipes");
            }

            Files.move(temporaryFile, file.toAbsolutePath(),
                    StandardCopyOption.REPLACE_EXISTING);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to save favorites.", e);
        } finally {
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // Best-effort temporary file cleanup.
                }
            }
        }
    }
}
