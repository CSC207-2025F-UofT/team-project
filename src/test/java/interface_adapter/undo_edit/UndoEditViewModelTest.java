package interface_adapter.undo_edit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class UndoEditViewModelTest {

    private int notifications;

    @Test
    void everyListenerIsToldAboutAChange() {
        UndoEditViewModel viewModel = new UndoEditViewModel();
        viewModel.addListener(() -> notifications++);
        viewModel.addListener(() -> notifications++);

        viewModel.notifyStateChanged();

        assertEquals(2, notifications);
    }

    @Test
    void stateCanBeReplaced() {
        UndoEditViewModel viewModel = new UndoEditViewModel();
        UndoEditState state = new UndoEditState();

        viewModel.setState(state);

        assertSame(state, viewModel.getState());
    }
}
