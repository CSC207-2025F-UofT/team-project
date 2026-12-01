package interface_adapter.undo_edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import interface_adapter.edit_saved_recipe.EditSavedRecipeState;
import interface_adapter.edit_saved_recipe.EditSavedRecipeViewModel;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.undo_edit.UndoEditOutputData;

class UndoEditPresenterTest {

    private EditSavedRecipeViewModel editViewModel;
    private UndoEditViewModel undoViewModel;
    private UndoEditPresenter presenter;
    private int formNotifications;
    private int undoNotifications;

    @BeforeEach
    void setUp() {
        editViewModel = new EditSavedRecipeViewModel();
        undoViewModel = new UndoEditViewModel();
        editViewModel.addListener(() -> formNotifications++);
        undoViewModel.addListener(() -> undoNotifications++);
        presenter = new UndoEditPresenter(editViewModel, undoViewModel);
    }

    @Test
    void successPutsTheOldValuesBackInTheFormAndReportsTheUndo() {
        EditSavedRecipeState form = editViewModel.getState();
        form.setNotes("Edited notes");
        form.setSuccessMessage("Saved changes to Teriyaki Chicken Casserole.");

        presenter.prepareSuccessView(new UndoEditOutputData("52772", "Teriyaki Chicken Casserole",
                2, "Original notes", List.of("Soy Sauce", "Water"), List.of("3/4 cup", "1/2 cup")));

        assertEquals("52772", form.getApiId());
        assertEquals("Teriyaki Chicken Casserole", form.getRecipeName());
        assertEquals("Original notes", form.getNotes());
        assertEquals(2, form.getServings());
        assertEquals(List.of("Soy Sauce", "Water"), form.getIngredientNames());
        assertEquals(List.of("3/4 cup", "1/2 cup"), form.getIngredientMeasures());
        assertNull(form.getSuccessMessage());
        assertNull(form.getErrorMessage());
        assertEquals(1, formNotifications);

        assertEquals("Undid your last change to Teriyaki Chicken Casserole.",
                undoViewModel.getState().getSuccessMessage());
        assertNull(undoViewModel.getState().getErrorMessage());
        assertEquals(1, undoNotifications);
    }

    @Test
    void failureReportsWhyAndLeavesTheFormAlone() {
        EditSavedRecipeState form = editViewModel.getState();
        form.setNotes("What the user typed");

        presenter.prepareFailView("There is nothing to undo.");

        assertEquals("What the user typed", form.getNotes());
        assertEquals("There is nothing to undo.", undoViewModel.getState().getErrorMessage());
        assertNull(undoViewModel.getState().getSuccessMessage());
        assertEquals(0, formNotifications);
        assertEquals(1, undoNotifications);
    }
}
