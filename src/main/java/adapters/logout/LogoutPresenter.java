package adapters.logout;

import adapters.ViewManagerModel;
import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;
import uses.logout.LogoutOutputBoundary;
import uses.logout.LogoutOutputData;

/**
 * Presenter for the log-out use case, which saves the user's collections and ends the session:
 * turns its results into view state.
 */
public final class LogoutPresenter implements LogoutOutputBoundary {
    private final TaskbarViewModel taskbarViewModel;
    private final ViewManagerModel viewManagerModel;
    private final String loginViewName;

    public LogoutPresenter(TaskbarViewModel taskbarViewModel, ViewManagerModel viewManagerModel,
                           String loginViewName) {
        this.taskbarViewModel = taskbarViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loginViewName = loginViewName;
    }

    @Override
    public void prepareSuccessView(LogoutOutputData outputData) {
        // Cleared, so the next user does not see this user's name or messages.
        taskbarViewModel.setState(TaskbarState.empty());
        taskbarViewModel.firePropertyChanged();
        viewManagerModel.setActiveView(loginViewName);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        // Still logged in, so the name stays.
        taskbarViewModel.setState(taskbarViewModel.getState().withStatus("", errorMessage));
        taskbarViewModel.firePropertyChanged();
    }
}
