package interface_adapter.edit_saved_recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;
import use_case.edit_saved_recipe.EditSavedRecipeOutputData;
import use_case.edit_saved_recipe.IngredientData;

class EditSavedRecipePresenterTest {

    @Test
    void successCopiesEditedRecipeIntoState() {
        // Arrange: view model, presenter, output data for "Teriyaki Chicken Casserole"
        EditSavedRecipeViewModel viewModel = new EditSavedRecipeViewModel();
        EditSavedRecipePresenter presenter = new EditSavedRecipePresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData());

        // Assert: apiId, notes, servings and both ingredient lists match, in order
        EditSavedRecipeState state = viewModel.getState();
        assertEquals("52772", state.getApiId());
        assertEquals("Less salt", state.getNotes());
        assertEquals(6, state.getServings());
        assertEquals(List.of("Soy Sauce", "Water"), state.getIngredientNames());
        assertEquals(List.of("1/2 cup", "1 cup"), state.getIngredientMeasures());
    }

    @Test
    void successSetsSavedMessageClearsErrorAndNotifiesOnce() {
        // Arrange: view model with a counting listener, presenter, an old error in the state
        EditSavedRecipeViewModel viewModel = new EditSavedRecipeViewModel();
        CountingListener listener = new CountingListener();
        viewModel.addListener(listener);
        viewModel.getState().setErrorMessage("Servings must be at least 1.");
        EditSavedRecipePresenter presenter = new EditSavedRecipePresenter(viewModel);

        // Act
        presenter.prepareSuccessView(teriyakiOutputData());

        // Assert: success message set, old error gone, listener fired exactly once
        assertEquals("Saved changes to Teriyaki Chicken Casserole.",
                viewModel.getState().getSuccessMessage());
        assertNull(viewModel.getState().getErrorMessage());
        assertEquals(1, listener.counter);
    }

    @Test
    void failSetsErrorKeepsFormFieldsAndNotifiesOnce() {
        // Arrange: view model with a counting listener, presenter, form values the user typed
        EditSavedRecipeViewModel viewModel = new EditSavedRecipeViewModel();
        CountingListener listener = new CountingListener();
        viewModel.addListener(listener);
        EditSavedRecipeState state = viewModel.getState();
        state.setApiId("52772");
        state.setNotes("Typed notes");
        state.setServings(0);
        state.setIngredientNames(List.of("Soy Sauce"));
        state.setIngredientMeasures(List.of("2 cups"));
        EditSavedRecipePresenter presenter = new EditSavedRecipePresenter(viewModel);

        // Act
        presenter.prepareFailView("Servings must be at least 1.");

        // Assert: error set, success null, typed values unchanged, listener fired once
        assertEquals("Servings must be at least 1.", state.getErrorMessage());
        assertNull(state.getSuccessMessage());
        assertEquals("52772", state.getApiId());
        assertEquals("Typed notes", state.getNotes());
        assertEquals(0, state.getServings());
        assertEquals(List.of("Soy Sauce"), state.getIngredientNames());
        assertEquals(List.of("2 cups"), state.getIngredientMeasures());
        assertEquals(1, listener.counter);
    }

    @Test
    void failAfterSuccessClearsSuccessMessage() {
        // Arrange: presenter that has already shown a success
        EditSavedRecipeViewModel viewModel = new EditSavedRecipeViewModel();
        EditSavedRecipePresenter presenter = new EditSavedRecipePresenter(viewModel);
        presenter.prepareSuccessView(teriyakiOutputData());

        // Act
        presenter.prepareFailView("This recipe is not in your collection.");

        // Assert: success is now null, so the view never shows both
        assertNull(viewModel.getState().getSuccessMessage());
        assertEquals("This recipe is not in your collection.",
                viewModel.getState().getErrorMessage());
    }

    /**
     * Builds output data for an edited Teriyaki Chicken Casserole with two rows.
     */
    private static EditSavedRecipeOutputData teriyakiOutputData() {
        return new EditSavedRecipeOutputData("52772", "Teriyaki Chicken Casserole", 6,
                "Less salt",
                List.of(new IngredientData("Soy Sauce", "1/2 cup"),
                        new IngredientData("Water", "1 cup")));
    }

    private static class CountingListener implements EditSavedRecipeViewModelListener {
        int counter = 0;

        @Override
        public void stateChanged() {
            counter++;
        }
    }
}
