package adapters.logout;

import adapters.ViewManagerModel;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;
import org.junit.jupiter.api.Test;
import uses.logout.LogoutOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LogoutPresenterTest {
    private final TaskbarViewModel viewModel = new TaskbarViewModel();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LogoutPresenter presenter =
            new LogoutPresenter(viewModel, viewManagerModel, "login");

    @Test
    void successGoesToLoginAndClearsTheTaskbar() {
        viewModel.setState(new TaskbarState("Saved.", ""));

        presenter.prepareSuccessView(new LogoutOutputData("alice"));

        assertEquals("login", viewManagerModel.getActiveView());
        assertEquals("", viewModel.getState().getMessage());
        assertEquals("", viewModel.getState().getError());
    }

    @Test
    void failureShowsErrorAndStaysOnTheCurrentView() {
        presenter.prepareFailView("Could not save.");

        assertEquals("Could not save.", viewModel.getState().getError());
        assertNull(viewManagerModel.getActiveView());
    }
}
