
package use_case.view_recipe;

import entity.Ingredient;
import entity.Recipe;
import org.junit.jupiter.api.Test;
import use_case.recipe.RecipeDataAccessInterface;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ViewRecipeInteractorTest {

    @Test
    public void testSuccessfulRecipeLookup() {
        FakeRecipeDataAccess dataAccess = new FakeRecipeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();

        dataAccess.recipe = new Recipe(
                "12345",
                "Chicken Curry",
                "Chicken",
                "Indian",
                "Cook the chicken and add curry powder.",
                "https://example.com/chicken.jpg",
                List.of(
                        new Ingredient("Chicken", "500 g"),
                        new Ingredient("Curry Powder", "2 tbsp")
                )
        );

        ViewRecipeInteractor interactor =
                new ViewRecipeInteractor(dataAccess, presenter);

        interactor.execute(new ViewRecipeInputData("12345"));

        assertEquals("12345", dataAccess.lastRecipeId);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertEquals("12345", presenter.outputData.getRecipeId());
        assertEquals("Chicken Curry", presenter.outputData.getName());
        assertEquals("Chicken", presenter.outputData.getCategory());

        assertEquals(
                "https://example.com/chicken.jpg",
                presenter.outputData.getImageUrl()
        );

        assertEquals(
                List.of("Chicken", "Curry Powder"),
                presenter.outputData.getIngredients()
        );

        assertEquals(
                List.of("500 g", "2 tbsp"),
                presenter.outputData.getMeasurements()
        );

        assertEquals(
                "Cook the chicken and add curry powder.",
                presenter.outputData.getInstructions()
        );
    }

    @Test
    public void testRecipeNotFound() {
        FakeRecipeDataAccess dataAccess = new FakeRecipeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();

        ViewRecipeInteractor interactor =
                new ViewRecipeInteractor(dataAccess, presenter);

        interactor.execute(new ViewRecipeInputData("invalid-id"));

        assertEquals("invalid-id", dataAccess.lastRecipeId);
        assertEquals("Recipe not found.", presenter.errorMessage);
        assertNull(presenter.outputData);
    }

    @Test
    public void testApiFailure() {
        FakeRecipeDataAccess dataAccess = new FakeRecipeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();

        dataAccess.failure =
                new IllegalStateException("TheMealDB request failed");

        ViewRecipeInteractor interactor =
                new ViewRecipeInteractor(dataAccess, presenter);

        interactor.execute(new ViewRecipeInputData("12345"));

        assertEquals("12345", dataAccess.lastRecipeId);

        assertEquals(
                "Could not load the recipe. Please try again.",
                presenter.errorMessage
        );

        assertNull(presenter.outputData);
    }

    @Test
    public void testRecipeWithoutIngredients() {
        FakeRecipeDataAccess dataAccess = new FakeRecipeDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();

        dataAccess.recipe = new Recipe(
                "12345",
                "Test Recipe",
                "Test Category",
                "Test Area",
                "Test Instructions",
                "",
                Collections.emptyList()
        );

        ViewRecipeInteractor interactor =
                new ViewRecipeInteractor(dataAccess, presenter);

        interactor.execute(new ViewRecipeInputData("12345"));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);
        assertTrue(presenter.outputData.getIngredients().isEmpty());
        assertTrue(presenter.outputData.getMeasurements().isEmpty());
    }

    private static class FakeRecipeDataAccess
            implements RecipeDataAccessInterface {

        private Recipe recipe;
        private IllegalStateException failure;
        private String lastRecipeId;

        @Override
        public List<Recipe> searchByName(String keyword) {
            return Collections.emptyList();
        }

        @Override
        public List<Recipe> filterByCategory(String category) {
            return Collections.emptyList();
        }

        @Override
        public List<String> getCategories() {
            return Collections.emptyList();
        }

        @Override
        public Recipe getRecipeByID(String id) {
            lastRecipeId = id;

            if (failure != null) {
                throw failure;
            }

            return recipe;
        }
    }

    private static class RecordingPresenter
            implements ViewRecipeOutputBoundary {

        private ViewRecipeOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                ViewRecipeOutputData outputData) {
            this.outputData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}