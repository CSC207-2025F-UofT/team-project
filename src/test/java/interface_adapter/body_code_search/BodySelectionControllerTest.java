package interface_adapter.body_code_search;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.SelectedBody;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BodySelectionControllerTest {

    /**
     * Tests to ensure getting state parameters on a blank selected body returns empty strings.
     */
    @Test
    void testSelectedBodyAccessorsBeforeSelection() {
        LoggedInState state = new LoggedInState();

        assertNull(state.getSelectedBody());
        assertEquals("", state.getSelectedObjectId());
        assertEquals("", state.getSelectedObjectName());
    }

    /**
     * Tests to ensure selecting a body saves it to the main view model.
     */
    @Test
    void testConfirmPreservesSelectedBody() {
        LoggedInViewModel mainViewModel = new LoggedInViewModel();

        // Atomic integer so as not to interfere with primary working thread.
        AtomicInteger notifications = new AtomicInteger();
        mainViewModel.addListener(() -> notifications.incrementAndGet());

        new BodySelectionController(mainViewModel).confirmSelection("163693", "Ryugu");

        assertEquals(new SelectedBody("163693", "Ryugu"), mainViewModel.getState().getSelectedBody());
    }

    /**
     * Tests to ensure the search confirm function does not alter the main view model beyond the
     * selected body parameter.
     */
    @Test
    void testConfirmIsolation() {
        LoggedInViewModel mainViewModel = new LoggedInViewModel();
        LoggedInState initialState = new LoggedInState();
        initialState.setUsername("astronomer");
        mainViewModel.setState(initialState);

        AtomicInteger notifications = new AtomicInteger();
        mainViewModel.addListener(() -> notifications.incrementAndGet());

        new BodySelectionController(mainViewModel).confirmSelection("163693", "Ryugu");

        assertEquals("astronomer", mainViewModel.getState().getUsername());
        assertEquals(1, notifications.get());
    }
}