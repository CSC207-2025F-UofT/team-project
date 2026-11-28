package navigation_bar;

import org.junit.jupiter.api.Test;
import use_case.menu_bar.SwitchViewInputBoundary;
import use_case.menu_bar.SwitchViewInteractor;
import use_case.menu_bar.SwitchViewOutputBoundary;

import static org.junit.jupiter.api.Assertions.*;


class SwitchViewInteractorTest {

    /**
     * Test that the interactor successfully switches to the requested view.
     */
    @Test
    void successViewTest() {
        // Track whether the presenter successfully prepares the success view
        boolean[] successViewCalled = {false};

        SwitchViewOutputBoundary presenter = new SwitchViewOutputBoundary() {
            @Override
            public void prepareSuccessView(String viewName) {
                successViewCalled[0] = true;

                // Check that the presenter receives the correct view name.
                assertEquals("home", viewName);
            }
        };

        SwitchViewInputBoundary interactor = new SwitchViewInteractor(presenter);
        interactor.execute("home");
        assertTrue(successViewCalled[0]);
    }
}
