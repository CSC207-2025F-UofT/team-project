package interface_adapter.edit_saved_recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModel;
import interface_adapter.view_saved_recipes.ViewSavedRecipesViewModelListener;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.view_recipe_details.IngredientDetail;
import use_case.view_recipe_details.ViewRecipeDetailsOutputData;

class EditRecipeFormPresenterTest {

    private static final String EDIT_VIEW_NAME = "edit recipe";
    private static final String SAVED_VIEW_NAME = "saved recipes";

    private EditSavedRecipeViewModel editViewModel;
    private ViewSavedRecipesViewModel savedViewModel;
    private ViewManagerModel viewManagerModel;
    private CountingEditListener editListener;
    private CountingSavedListener savedListener;
    private CountingViewListener viewListener;
    private EditRecipeFormPresenter presenter;

    @BeforeEach
    void setUp() {
        editViewModel = new EditSavedRecipeViewModel();
        savedViewModel = new ViewSavedRecipesViewModel();
        viewManagerModel = new ViewManagerModel();
        viewManagerModel.setState(SAVED_VIEW_NAME);

        editListener = new CountingEditListener();
        savedListener = new CountingSavedListener();
        viewListener = new CountingViewListener();
        editViewModel.addListener(editListener);
        savedViewModel.addListener(savedListener);
        viewManagerModel.addListener(viewListener);

        presenter = new EditRecipeFormPresenter(
                editViewModel, savedViewModel, viewManagerModel, EDIT_VIEW_NAME);
    }

    @Test
    void successCopiesRecipeIntoEditState() {
        // Act
        presenter.prepareSuccessView(teriyakiOutputData());

        // Assert: every form field matches the output data, rows in order
        EditSavedRecipeState state = editViewModel.getState();
        assertEquals("52772", state.getApiId());
        assertEquals("Teriyaki Chicken Casserole", state.getRecipeName());
        assertEquals("Less salt", state.getNotes());
        assertEquals(6, state.getServings());
        assertEquals(List.of("Soy Sauce", "Water"), state.getIngredientNames());
        assertEquals(List.of("1/2 cup", "1 cup"), state.getIngredientMeasures());
    }

    @Test
    void successClearsOldMessagesAndNotifiesEditViewOnce() {
        // Arrange: messages left over from editing another recipe
        editViewModel.getState().setSuccessMessage("Saved changes to Tacos.");
        editViewModel.getState().setErrorMessage("Servings must be at least 1.");

        // Act
        presenter.prepareSuccessView(teriyakiOutputData());

        // Assert: both messages gone, edit view told once
        assertNull(editViewModel.getState().getSuccessMessage());
        assertNull(editViewModel.getState().getErrorMessage());
        assertEquals(1, editListener.counter);
    }

    @Test
    void successSwitchesToEditView() {
        // Act
        presenter.prepareSuccessView(teriyakiOutputData());

        // Assert: the edit screen is current, and the view manager was told once
        assertEquals(EDIT_VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertEquals(1, viewListener.counter);
    }

    @Test
    void failShowsMessageOnSavedRecipesAndStaysThere() {
        // Act
        presenter.prepareFailView("Could not load this recipe's details.");

        // Assert: message on Saved Recipes, that view told once, no screen switch
        assertEquals("Could not load this recipe's details.",
                savedViewModel.getState().getMessage());
        assertEquals(1, savedListener.counter);
        assertEquals(SAVED_VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertEquals(0, viewListener.counter);
    }

    @Test
    void failLeavesEditFormUntouched() {
        // Act
        presenter.prepareFailView("Could not load this recipe's details.");

        // Assert: edit state still empty, edit view never told
        assertNull(editViewModel.getState().getApiId());
        assertEquals(0, editListener.counter);
    }

    private static ViewRecipeDetailsOutputData teriyakiOutputData() {
        List<IngredientDetail> rows = List.of(
                new IngredientDetail("Soy Sauce", "1/2 cup"),
                new IngredientDetail("Water", "1 cup"));
        return new ViewRecipeDetailsOutputData("52772", "Teriyaki Chicken Casserole",
                "Chicken", "https://example.com/52772.jpg", "Cook it.", 6, "Less salt",
                true, rows);
    }

    private static class CountingEditListener implements EditSavedRecipeViewModelListener {
        int counter = 0;

        @Override
        public void stateChanged() {
            counter++;
        }
    }

    private static class CountingSavedListener implements ViewSavedRecipesViewModelListener {
        int counter = 0;

        @Override
        public void stateChanged() {
            counter++;
        }
    }

    private static class CountingViewListener implements ViewManagerModelListener {
        int counter = 0;

        @Override
        public void viewChanged() {
            counter++;
        }
    }
}
