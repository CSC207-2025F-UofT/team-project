package use_case.view_recipe_details;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Ingredient;
import entity.Recipe;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import use_case.common.RecipeServiceException;

class ViewRecipeDetailsInteractorTest {

    private static final String API_ID = "52772";

    @Test
    void savedRecipeShowsEditsWithoutCallingGateway() {
        // Arrange: collection holds an edited copy; gateway would return the API version
        FakeDataAccess dataAccess = new FakeDataAccess();
        dataAccess.add(new Recipe(API_ID, "Teriyaki Chicken Casserole", "Chicken",
                sampleIngredients(), "Preheat oven to 350F.", "https://img/teriyaki.jpg",
                4, "Less salt"));
        FakeGateway gateway = new FakeGateway(sampleRecipe());
        RecordingPresenter presenter = new RecordingPresenter();
        ViewRecipeDetailsInputBoundary interactor =
                new ViewRecipeDetailsInteractor(dataAccess, gateway, presenter);

        // Act
        interactor.execute(new ViewRecipeDetailsInputData(API_ID));

        // Assert: edited servings and notes show, saved is true, gateway never asked
        assertNotNull(presenter.successData);
        assertEquals(4, presenter.successData.getServings());
        assertEquals("Less salt", presenter.successData.getNotes());
        assertTrue(presenter.successData.isSaved());
        assertEquals(0, gateway.fetchCount);
        assertNull(presenter.failMessage);
    }

    @Test
    void unsavedRecipeComesFromGatewayWithEveryField() {
        // Arrange: empty collection, gateway returns the sample recipe
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakeGateway gateway = new FakeGateway(sampleRecipe());
        RecordingPresenter presenter = new RecordingPresenter();
        ViewRecipeDetailsInputBoundary interactor =
                new ViewRecipeDetailsInteractor(dataAccess, gateway, presenter);

        // Act
        interactor.execute(new ViewRecipeDetailsInputData(API_ID));

        // Assert: every field copied, saved is false, defaults for servings and notes
        ViewRecipeDetailsOutputData output = presenter.successData;
        assertNotNull(output);
        assertEquals(1, gateway.fetchCount);
        assertEquals(API_ID, output.getApiId());
        assertEquals("Teriyaki Chicken Casserole", output.getName());
        assertEquals("Chicken", output.getCategory());
        assertEquals("https://img/teriyaki.jpg", output.getImageUrl());
        assertEquals("Preheat oven to 350F.", output.getInstructions());
        assertEquals(Recipe.DEFAULT_SERVINGS, output.getServings());
        assertEquals("", output.getNotes());
        assertFalse(output.isSaved());

        // Assert: ingredient rows in order
        List<IngredientDetail> rows = output.getIngredients();
        assertEquals(2, rows.size());
        assertEquals("Soy Sauce", rows.get(0).getName());
        assertEquals("3/4 cup", rows.get(0).getMeasure());
        assertEquals("Water", rows.get(1).getName());
        assertEquals("1/2 cup", rows.get(1).getMeasure());
        assertNull(presenter.failMessage);
    }

    @Test
    void serviceErrorPreparesFailView() {
        // Arrange: empty collection, gateway throws
        FakeDataAccess dataAccess = new FakeDataAccess();
        FakeGateway gateway = new FakeGateway(null);
        RecordingPresenter presenter = new RecordingPresenter();
        ViewRecipeDetailsInputBoundary interactor =
                new ViewRecipeDetailsInteractor(dataAccess, gateway, presenter);

        // Act
        interactor.execute(new ViewRecipeDetailsInputData(API_ID));

        // Assert: fail message, success never called
        assertEquals(ViewRecipeDetailsInteractor.LOAD_FAILED_MESSAGE, presenter.failMessage);
        assertEquals(1, gateway.fetchCount);
        assertNull(presenter.successData);
    }

    /** Builds the recipe as TheMealDB would return it: default servings, no notes. */
    private static Recipe sampleRecipe() {
        return new Recipe(API_ID, "Teriyaki Chicken Casserole", "Chicken",
                sampleIngredients(), "Preheat oven to 350F.", "https://img/teriyaki.jpg");
    }

    /** Two ingredient rows with different values, so order bugs show. */
    private static List<Ingredient> sampleIngredients() {
        return List.of(
                new Ingredient("Soy Sauce", "3/4 cup"),
                new Ingredient("Water", "1/2 cup"));
    }

    /** Stores recipes in a map, keyed by apiId. */
    private static class FakeDataAccess implements ViewRecipeDetailsDataAccessInterface {
        private final Map<String, Recipe> recipes = new HashMap<>();

        void add(Recipe recipe) {
            recipes.put(recipe.getApiId(), recipe);
        }

        @Override
        public Recipe getSavedRecipe(String apiId) {
            return recipes.get(apiId);
        }
    }

    /** Returns a fixed recipe or throws, and counts how often it was asked. */
    private static class FakeGateway implements ViewRecipeDetailsGateway {
        private final Recipe recipeToReturn;
        private int fetchCount;

        /** Pass null to make every fetch throw RecipeServiceException. */
        FakeGateway(Recipe recipeToReturn) {
            this.recipeToReturn = recipeToReturn;
        }

        @Override
        public Recipe fetchById(String apiId) throws RecipeServiceException {
            fetchCount++;
            if (recipeToReturn == null) {
                throw new RecipeServiceException("Service Unavailable");
            }
            return recipeToReturn;
        }
    }

    /** Records what the interactor sent, so tests can assert on it. */
    private static class RecordingPresenter implements ViewRecipeDetailsOutputBoundary {
        private ViewRecipeDetailsOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(ViewRecipeDetailsOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.failMessage = errorMessage;
        }
    }
}
