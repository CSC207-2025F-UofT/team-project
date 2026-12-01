package use_case.edit_saved_recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Ingredient;
import entity.Recipe;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EditSavedRecipeInteractorTest {

    private static final String API_ID = "52772";

    @Test
    void successEditsRecipeSavesItAndPreparesSuccessView() {
        // Arrange: collection holds the sample recipe; form changes notes,
        // servings and the second ingredient
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(
                new IngredientData("Soy Sauce", "3/4 cup"),
                new IngredientData("Chicken Stock", "1/2 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 4, rows));

        // Assert: recipe changed, DAO saved once, output data matches, no fail message
        Recipe saved = dataAccess.getSavedRecipe(API_ID);
        assertEquals("Less salt", saved.getUserNotes());
        assertEquals(4, saved.getServings());
        assertEquals(List.of(new Ingredient("Soy Sauce", "3/4 cup"),
                new Ingredient("Chicken Stock", "1/2 cup")), saved.getIngredients());
        assertEquals(1, dataAccess.getSaveCount());

        EditSavedRecipeOutputData output = presenter.successData;
        assertNotNull(output);
        assertEquals(API_ID, output.getApiId());
        assertEquals("Teriyaki Chicken Casserole", output.getName());
        assertEquals(4, output.getServings());
        assertEquals("Less salt", output.getNotes());
        assertEquals(2, output.getIngredients().size());
        assertEquals("Chicken Stock", output.getIngredients().get(1).getName());
        assertEquals("1/2 cup", output.getIngredients().get(1).getMeasure());
        assertNull(presenter.failMessage);
    }

    @Test
    void recipeNotSavedFailsWithoutSaving() {
        // Arrange: empty collection
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 4, originalRows()));

        // Assert: NOT_SAVED_MESSAGE, DAO never saved, no success data
        assertEquals(EditSavedRecipeInteractor.NOT_SAVED_MESSAGE, presenter.failMessage);
        assertEquals(0, dataAccess.getSaveCount());
        assertNull(presenter.successData);
    }

    @Test
    void servingsBelowOneFailsAndLeavesRecipeUnchanged() {
        // Arrange: collection holds the sample recipe; form has servings 0
        // and also changes the notes
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 0, originalRows()));

        // Assert: INVALID_SERVINGS_MESSAGE, notes and servings unchanged, DAO never saved
        assertEquals(EditSavedRecipeInteractor.INVALID_SERVINGS_MESSAGE, presenter.failMessage);
        assertRecipeUnchanged(dataAccess.getSavedRecipe(API_ID));
        assertEquals(0, dataAccess.getSaveCount());
        assertNull(presenter.successData);
    }

    @Test
    void wrongIngredientCountFailsAndLeavesRecipeUnchanged() {
        // Arrange: collection holds the sample recipe; form has one ingredient
        // row instead of two
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(new IngredientData("Soy Sauce", "3/4 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 4, rows));

        // Assert: INGREDIENT_COUNT_MESSAGE, recipe unchanged, DAO never saved
        assertEquals(EditSavedRecipeInteractor.INGREDIENT_COUNT_MESSAGE, presenter.failMessage);
        assertRecipeUnchanged(dataAccess.getSavedRecipe(API_ID));
        assertEquals(0, dataAccess.getSaveCount());
        assertNull(presenter.successData);
    }

    @Test
    void blankIngredientNameFailsAndLeavesRecipeUnchanged() {
        // Arrange: collection holds the sample recipe; form blanks one
        // ingredient name and also changes notes and servings
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(
                new IngredientData("Soy Sauce", "3/4 cup"),
                new IngredientData("   ", "1/2 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 4, rows));

        // Assert: BLANK_INGREDIENT_MESSAGE, recipe unchanged, DAO never saved
        assertEquals(EditSavedRecipeInteractor.BLANK_INGREDIENT_MESSAGE, presenter.failMessage);
        assertRecipeUnchanged(dataAccess.getSavedRecipe(API_ID));
        assertEquals(0, dataAccess.getSaveCount());
        assertNull(presenter.successData);
    }

    @Test
    void nullIngredientNameFailsAndLeavesRecipeUnchanged() {
        // Arrange: collection holds the sample recipe; form sends a null name
        // for one ingredient and also changes notes and servings
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(
                new IngredientData("Soy Sauce", "3/4 cup"),
                new IngredientData(null, "1/2 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "Less salt", 4, rows));

        // Assert: BLANK_INGREDIENT_MESSAGE, recipe unchanged, DAO never saved
        assertEquals(EditSavedRecipeInteractor.BLANK_INGREDIENT_MESSAGE, presenter.failMessage);
        assertRecipeUnchanged(dataAccess.getSavedRecipe(API_ID));
        assertEquals(0, dataAccess.getSaveCount());
        assertNull(presenter.successData);
    }

    @Test
    void editThatCreatesDuplicateMidwaySavesCorrectOrder() {
        // Arrange: sample recipe is [Soy Sauce, Water]; form is [Water, Rice],
        // so after row 0 the recipe briefly holds Water twice
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(
                new IngredientData("Water", "1/2 cup"),
                new IngredientData("Rice", "1 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "", 1, rows));

        // Assert: saved ingredients are exactly [Water, Rice], in that order
        assertEquals(List.of(new Ingredient("Water", "1/2 cup"), new Ingredient("Rice", "1 cup")),
                dataAccess.getSavedRecipe(API_ID).getIngredients());
    }

    @Test
    void swappingTwoRowsSavesSwappedOrder() {
        // Arrange: sample recipe is [Soy Sauce, Water]; form is [Water, Soy Sauce]
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());
        List<IngredientData> rows = List.of(
                new IngredientData("Water", "1/2 cup"),
                new IngredientData("Soy Sauce", "3/4 cup"));

        // Act
        interactor.execute(new EditSavedRecipeInputData(API_ID, "", 1, rows));

        // Assert: saved ingredients are exactly [Water, Soy Sauce], in that order
        assertEquals(List.of(new Ingredient("Water", "1/2 cup"),
                        new Ingredient("Soy Sauce", "3/4 cup")),
                dataAccess.getSavedRecipe(API_ID).getIngredients());
    }

    @Test
    void unchangedFormSucceedsAndSaves() {
        // Arrange: collection holds the sample recipe; form matches it exactly
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        dataAccess.add(sampleRecipe());

        // Act
        interactor.execute(new EditSavedRecipeInputData(
                API_ID, "", Recipe.DEFAULT_SERVINGS, originalRows()));

        // Assert: success, DAO saved once, recipe still matches the sample
        assertNull(presenter.failMessage);
        assertNotNull(presenter.successData);
        assertEquals(1, dataAccess.getSaveCount());
        assertRecipeUnchanged(dataAccess.getSavedRecipe(API_ID));
    }

    @Test
    void nullNotesSavesEmptyNotes() {
        // Arrange: collection holds the sample recipe with notes; form sends null notes
        FakeEditDataAccess dataAccess = new FakeEditDataAccess();
        RecordingPresenter presenter = new RecordingPresenter();
        EditSavedRecipeInputBoundary interactor =
                new EditSavedRecipeInteractor(dataAccess, presenter);
        Recipe recipe = sampleRecipe();
        recipe.updateNotes("Less salt");
        dataAccess.add(recipe);

        // Act
        interactor.execute(new EditSavedRecipeInputData(
                API_ID, null, Recipe.DEFAULT_SERVINGS, originalRows()));

        // Assert: success, saved notes are "" (not null, not the old notes)
        assertNull(presenter.failMessage);
        assertEquals(1, dataAccess.getSaveCount());
        assertEquals("", dataAccess.getSavedRecipe(API_ID).getUserNotes());
        assertEquals("", presenter.successData.getNotes());
    }

    /** Form rows that match sampleRecipe's ingredients exactly. */
    private static List<IngredientData> originalRows() {
        return List.of(
                new IngredientData("Soy Sauce", "3/4 cup"),
                new IngredientData("Water", "1/2 cup"));
    }

    /** Checks the recipe still has sampleRecipe's notes, servings and ingredients. */
    private static void assertRecipeUnchanged(Recipe recipe) {
        assertEquals("", recipe.getUserNotes());
        assertEquals(Recipe.DEFAULT_SERVINGS, recipe.getServings());
        assertEquals(sampleRecipe().getIngredients(), recipe.getIngredients());
    }

    /** Builds a small valid recipe with the test's API_ID, 1 serving and no notes. */
    private static Recipe sampleRecipe() {
        List<Ingredient> ingredients = List.of(
                new Ingredient("Soy Sauce", "3/4 cup"),
                new Ingredient("Water", "1/2 cup"));
        return new Recipe(API_ID, "Teriyaki Chicken Casserole", "Chicken", ingredients,
                "Preheat oven to 350F.", "");
    }

    /** Stores recipes in a map and counts how often save was called. */
    private static class FakeEditDataAccess implements EditSavedRecipeDataAccessInterface {
        private final Map<String, Recipe> recipes = new HashMap<>();
        private int saveCount;

        @Override
        public Recipe getSavedRecipe(String apiId) {
            return recipes.get(apiId);
        }

        @Override
        public void save(Recipe recipe) {
            saveCount++;
            recipes.put(recipe.getApiId(), recipe);
        }

        /** Test setup: stores a recipe without counting it as a save. */
        void add(Recipe recipe) {
            recipes.put(recipe.getApiId(), recipe);
        }

        int getSaveCount() {
            return saveCount;
        }
    }

    /** Records what the interactor sent, so tests can assert on it. */
    private static class RecordingPresenter implements EditSavedRecipeOutputBoundary {
        private EditSavedRecipeOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(EditSavedRecipeOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.failMessage = errorMessage;
        }
    }
}
