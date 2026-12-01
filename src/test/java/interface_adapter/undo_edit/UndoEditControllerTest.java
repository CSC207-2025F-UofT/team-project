package interface_adapter.undo_edit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import use_case.undo_edit.UndoEditInputData;

class UndoEditControllerTest {

    private UndoEditInputData received;

    @Test
    void sendsTheRecipesApiIdToTheUseCase() {
        UndoEditController controller = new UndoEditController(input -> received = input);

        controller.execute("52772");

        assertEquals("52772", received.getApiId());
    }
}
