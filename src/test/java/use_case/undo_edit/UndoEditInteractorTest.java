package use_case.undo_edit;

import data_access.InMemoryRecipeDataAccessObject;
import data_access.InMemoryRecipeEditHistory;
import entity.Ingredient;
import entity.Recipe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.edit_saved_recipe.EditSavedRecipeInputData;
import use_case.edit_saved_recipe.EditSavedRecipeInteractor;
import use_case.edit_saved_recipe.EditSavedRecipeOutputBoundary;
import use_case.edit_saved_recipe.EditSavedRecipeOutputData;
import use_case.edit_saved_recipe.IngredientData;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests for {@link UndoEditInteractor}. Edits are made through the real
 * {@link EditSavedRecipeInteractor}, sharing one caretaker, as the app does.
 */
class UndoEditInteractorTest {

    private static final String API_ID = "52772";

    private InMemoryRecipeDataAccessObject recipes;
    private InMemoryRecipeEditHistory history;
    private EditSavedRecipeInteractor edit;
    private RecordingPresenter presenter;
    private UndoEditInteractor undo;

    @BeforeEach
    void setUp() {
        recipes = new InMemoryRecipeDataAccessObject();
        recipes.save(new Recipe(API_ID, "Teriyaki Chicken Casserole", "Chicken",
                List.of(new Ingredient("Soy Sauce", "3/4 cup"), new Ingredient("Water", "1/2 cup")),
                "Bake.", "", 2, "Original notes"));
        history = new InMemoryRecipeEditHistory();
        edit = new EditSavedRecipeInteractor(recipes, new IgnoringEditPresenter(), history);
        presenter = new RecordingPresenter();
        undo = new UndoEditInteractor(recipes, history, presenter);
    }

    private void editTo(String notes, int servings, String secondIngredient) {
        edit.execute(new EditSavedRecipeInputData(API_ID, notes, servings, List.of(
                new IngredientData("Soy Sauce", "3/4 cup"),
                new IngredientData(secondIngredient, "1/2 cup"))));
    }

    @Test
    void undoAfterAnEditRestoresTheRecipeAndSavesIt() {
        editTo("Less salt", 4, "Chicken Stock");

        undo.execute(new UndoEditInputData(API_ID));

        Recipe saved = recipes.getSavedRecipe(API_ID);
        assertEquals("Original notes", saved.getUserNotes());
        assertEquals(2, saved.getServings());
        assertEquals("Water", saved.getIngredients().get(1).getName());

        UndoEditOutputData output = presenter.successData;
        assertEquals(API_ID, output.getApiId());
        assertEquals("Teriyaki Chicken Casserole", output.getName());
        assertEquals(2, output.getServings());
        assertEquals("Original notes", output.getNotes());
        assertEquals(List.of("Soy Sauce", "Water"), output.getIngredientNames());
        assertEquals(List.of("3/4 cup", "1/2 cup"), output.getIngredientMeasures());
        assertNull(presenter.failMessage);
    }

    @Test
    void undoWithNothingToUndoFailsAndChangesNothing() {
        undo.execute(new UndoEditInputData(API_ID));

        assertEquals(UndoEditInteractor.NOTHING_TO_UNDO_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
        assertEquals("Original notes", recipes.getSavedRecipe(API_ID).getUserNotes());
    }

    @Test
    void twoEditsAreUndoneNewestFirst() {
        editTo("First edit", 3, "Mirin");
        editTo("Second edit", 5, "Sake");

        undo.execute(new UndoEditInputData(API_ID));
        assertEquals("First edit", recipes.getSavedRecipe(API_ID).getUserNotes());

        undo.execute(new UndoEditInputData(API_ID));
        assertEquals("Original notes", recipes.getSavedRecipe(API_ID).getUserNotes());
        assertEquals("Water", recipes.getSavedRecipe(API_ID).getIngredients().get(1).getName());
    }

    @Test
    void rejectedEditLeavesNothingToUndo() {
        editTo("Bad edit", 0, "Chicken Stock");

        undo.execute(new UndoEditInputData(API_ID));

        assertEquals(UndoEditInteractor.NOTHING_TO_UNDO_MESSAGE, presenter.failMessage);
    }

    @Test
    void recipeNotSavedFails() {
        undo.execute(new UndoEditInputData("99999"));

        assertEquals(UndoEditInteractor.NOT_SAVED_MESSAGE, presenter.failMessage);
        assertNull(presenter.successData);
    }

    /** The edit's own result is not what these tests check. */
    private static class IgnoringEditPresenter implements EditSavedRecipeOutputBoundary {
        @Override
        public void prepareSuccessView(EditSavedRecipeOutputData outputData) {
        }

        @Override
        public void prepareFailView(String errorMessage) {
        }
    }

    /** Records what the undo interactor sent. */
    private static class RecordingPresenter implements UndoEditOutputBoundary {
        private UndoEditOutputData successData;
        private String failMessage;

        @Override
        public void prepareSuccessView(UndoEditOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failMessage = errorMessage;
        }
    }
}