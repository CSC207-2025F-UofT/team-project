package org.example.cocktailcraft.profile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.entity.User;
import org.example.cocktailcraft.use_case.profile.ProfileCatalogDataAccessInterface;
import org.example.cocktailcraft.use_case.profile.ProfileInteractor;
import org.example.cocktailcraft.use_case.profile.ProfileOutputBoundary;
import org.example.cocktailcraft.use_case.profile.ProfileOutputData;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeDataAccessInterface;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProfileInteractorTest {

    private final InMemorySessionDataAccessObject sessionDAO =
            new InMemorySessionDataAccessObject();

    private final Map<String, User> users = new HashMap<>();

    private final Map<String, Cocktail> catalog = new HashMap<>();

    private List<CustomRecipe> recipes = List.of();

    private final TestPresenter presenter = new TestPresenter();

    @Test
    void unauthenticatedUserTest() {
        createInteractor().execute();

        assertFailure("Please log in to view your profile.");
    }

    @Test
    void unknownUserTest() {
        sessionDAO.setCurrentUserId("unknown-user");

        createInteractor().execute();

        assertFailure("User account not found.");
    }

    @Test
    void emptyProfileTest() {
        createUser("user-1", "alice");
        sessionDAO.setCurrentUserId("user-1");

        createInteractor().execute();

        assertSuccess("alice", List.of(), List.of());
    }

    @Test
    void favouriteNamesTest() {
        final User alice = createUser("user-1", "alice");

        catalog.put("item-1", createCocktail("item-1", "Item A"));
        catalog.put("item-2", createCocktail("item-2", "Item B"));

        alice.favourite("item-1");
        alice.favourite("item-2");

        sessionDAO.setCurrentUserId("user-1");

        createInteractor().execute();

        assertSuccess(
                "alice",
                List.of("Item A", "Item B"),
                List.of()
        );
    }

    @Test
    void customRecipeNamesTest() {
        createUser("user-1", "alice");

        recipes = List.of(
                createRecipe("recipe-1", "user-1", "Recipe A"),
                createRecipe("recipe-2", "user-1", "Recipe B"),
                createRecipe("recipe-3", "user-2", "Recipe C")
        );

        sessionDAO.setCurrentUserId("user-1");

        createInteractor().execute();

        assertSuccess(
                "alice",
                List.of(),
                List.of("Recipe A", "Recipe B")
        );
    }

    @Test
    void separateUserProfilesTest() {
        final User alice = createUser("user-1", "alice");
        final User bob = createUser("user-2", "bob");

        catalog.put("item-1", createCocktail("item-1", "Item A"));
        catalog.put("item-2", createCocktail("item-2", "Item B"));

        alice.favourite("item-1");
        bob.favourite("item-2");

        recipes = List.of(
                createRecipe("recipe-1", "user-1", "Recipe A"),
                createRecipe("recipe-2", "user-2", "Recipe B")
        );

        final ProfileInteractor interactor = createInteractor();

        sessionDAO.setCurrentUserId("user-1");
        interactor.execute();

        assertSuccess(
                "alice",
                List.of("Item A"),
                List.of("Recipe A")
        );

        sessionDAO.clearSession();
        sessionDAO.setCurrentUserId("user-2");
        interactor.execute();

        assertSuccess(
                "bob",
                List.of("Item B"),
                List.of("Recipe B")
        );
    }

    @Test
    void missingFavouriteTest() {
        final User alice = createUser("user-1", "alice");

        catalog.put("item-1", createCocktail("item-1", "Item A"));

        alice.favourite("item-1");
        alice.favourite("missing-item");

        sessionDAO.setCurrentUserId("user-1");

        createInteractor().execute();

        assertSuccess(
                "alice",
                List.of("Item A"),
                List.of()
        );
    }

    @Test
    void recipeDataAccessFailureTest() {
        createUser("user-1", "alice");
        sessionDAO.setCurrentUserId("user-1");

        final ProfileRecipeDataAccessInterface failingRecipeDAO =
                ownerId -> {
                    throw new IOException("Unable to read file.");
                };

        final ProfileInteractor interactor = new ProfileInteractor(
                users::get,
                catalog::get,
                failingRecipeDAO,
                sessionDAO,
                presenter
        );

        interactor.execute();

        assertFailure("Unable to load profile information.");
    }

    @Test
    void catalogDataAccessFailureTest() {
        final User alice = createUser("user-1", "alice");
        alice.favourite("item-1");

        sessionDAO.setCurrentUserId("user-1");

        final ProfileCatalogDataAccessInterface failingCatalogDAO =
                itemId -> {
                    throw new RuntimeException("Dataset unavailable.");
                };

        final ProfileInteractor interactor = new ProfileInteractor(
                users::get,
                failingCatalogDAO,
                this::findRecipesByOwnerId,
                sessionDAO,
                presenter
        );

        interactor.execute();

        assertFailure("Unable to load profile information.");
    }

    @Test
    void profileAfterLogoutTest() {
        createUser("user-1", "alice");
        sessionDAO.setCurrentUserId("user-1");

        final ProfileInteractor interactor = createInteractor();

        interactor.execute();

        assertSuccess("alice", List.of(), List.of());

        sessionDAO.clearSession();

        interactor.execute();

        assertFailure("Please log in to view your profile.");
        assertTrue(!sessionDAO.isLoggedIn());
    }

    private ProfileInteractor createInteractor() {
        return new ProfileInteractor(
                users::get,
                catalog::get,
                this::findRecipesByOwnerId,
                sessionDAO,
                presenter
        );
    }

    private User createUser(String id, String username) {
        final User user = new User(id, username);
        users.put(id, user);
        return user;
    }

    private Cocktail createCocktail(String id, String name) {
        return new Cocktail(
                id,
                name,
                List.of(),
                new Tags(Set.of())
        );
    }

    private CustomRecipe createRecipe(String id,
                                      String ownerId,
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

    private List<CustomRecipe> findRecipesByOwnerId(String ownerId) {
        return recipes.stream()
                .filter(recipe -> recipe.getOwnerId().equals(ownerId))
                .collect(Collectors.toList());
    }

    private void assertSuccess(String username,
                               List<String> favouriteNames,
                               List<String> customRecipeNames) {
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertEquals(username,
                presenter.outputData.getUsername());

        assertEquals(favouriteNames,
                presenter.outputData.getFavouriteNames());

        assertEquals(customRecipeNames,
                presenter.outputData.getCustomRecipeNames());
    }

    private void assertFailure(String expectedError) {
        assertNull(presenter.outputData);
        assertEquals(expectedError, presenter.errorMessage);
    }

    private static class TestPresenter
            implements ProfileOutputBoundary {

        private ProfileOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(ProfileOutputData outputData) {
            this.outputData = outputData;
            this.errorMessage = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.outputData = null;
            this.errorMessage = errorMessage;
        }
    }
}
