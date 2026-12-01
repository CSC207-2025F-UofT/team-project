package org.example.cocktailcraft.profile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeDataAccessInterface;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProfileRecipeDataAccessTest {

    @TempDir
    Path tempDir;

    @Test
    void findMultipleRecipesForSameOwner() throws IOException {
        final FileCustomRecipeDataAccessObject dataAccess =
                createDataAccess();

        dataAccess.save(createRecipe("recipe-1", "user-1", "Recipe A"));
        dataAccess.save(createRecipe("recipe-2", "user-1", "Recipe B"));

        final List<CustomRecipe> result =
                dataAccess.findByOwnerId("user-1");

        assertEquals(2, result.size());
        assertEquals("recipe-1", result.get(0).getId());
        assertEquals("recipe-2", result.get(1).getId());
    }

    @Test
    void findRecipesForCorrectOwner() throws IOException {
        final FileCustomRecipeDataAccessObject dataAccess =
                createDataAccess();

        dataAccess.save(createRecipe("recipe-1", "user-1", "Recipe A"));
        dataAccess.save(createRecipe("recipe-2", "user-2", "Recipe B"));
        dataAccess.save(createRecipe("recipe-3", "user-1", "Recipe C"));

        final ProfileRecipeDataAccessInterface profileDataAccess =
                dataAccess;

        final List<CustomRecipe> firstUserRecipes =
                profileDataAccess.findByOwnerId("user-1");

        final List<CustomRecipe> secondUserRecipes =
                profileDataAccess.findByOwnerId("user-2");

        assertEquals(2, firstUserRecipes.size());
        assertEquals(1, secondUserRecipes.size());

        for (CustomRecipe recipe : firstUserRecipes) {
            assertEquals("user-1", recipe.getOwnerId());
        }

        assertEquals("user-2", secondUserRecipes.get(0).getOwnerId());
        assertEquals("recipe-2", secondUserRecipes.get(0).getId());
    }

    @Test
    void findRecipesForUnknownOwner() throws IOException {
        final FileCustomRecipeDataAccessObject dataAccess =
                createDataAccess();

        dataAccess.save(createRecipe("recipe-1", "user-1", "Recipe A"));

        final List<CustomRecipe> result =
                dataAccess.findByOwnerId("unknown-user");

        assertTrue(result.isEmpty());
    }

    @Test
    void findRecipesWhenFileDoesNotExist() throws IOException {
        final FileCustomRecipeDataAccessObject dataAccess =
                createDataAccess();

        final List<CustomRecipe> result =
                dataAccess.findByOwnerId("user-1");

        assertTrue(result.isEmpty());
    }

    @Test
    void findRecipesWhenFileIsInvalid() throws IOException {
        final Path filePath = tempDir.resolve("custom-recipes.json");

        Files.writeString(filePath, "invalid JSON");

        final FileCustomRecipeDataAccessObject dataAccess =
                new FileCustomRecipeDataAccessObject(filePath);

        assertThrows(IOException.class,
                () -> dataAccess.findByOwnerId("user-1"));
    }

    @Test
    void returnedListIsUnmodifiable() throws IOException {
        final FileCustomRecipeDataAccessObject dataAccess =
                createDataAccess();

        dataAccess.save(createRecipe("recipe-1", "user-1", "Recipe A"));

        final List<CustomRecipe> result =
                dataAccess.findByOwnerId("user-1");

        assertThrows(UnsupportedOperationException.class,
                () -> result.add(
                        createRecipe("recipe-2", "user-1", "Recipe B")));
    }

    private FileCustomRecipeDataAccessObject createDataAccess() {
        return new FileCustomRecipeDataAccessObject(
                tempDir.resolve("custom-recipes.json"));
    }

    private CustomRecipe createRecipe(String id, String ownerId,
                                      String name) {
        return new CustomRecipe(
                id,
                ownerId,
                "original-1",
                name,
                List.of(),
                ""
        );
    }
}
