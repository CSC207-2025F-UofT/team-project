package adapters.saveUser;

import adapters.taskbar.TaskbarState;
import adapters.taskbar.TaskbarViewModel;
import uses.saveUser.SaveUserOutputBoundary;
import uses.saveUser.SaveUserOutputData;

public final class SaveUserPresenter implements SaveUserOutputBoundary {
    static final String SAVED_MESSAGE = "Saved.";

    private final TaskbarViewModel taskbarViewModel;

    public SaveUserPresenter(TaskbarViewModel taskbarViewModel) {
        this.taskbarViewModel = taskbarViewModel;
    }

    @Override
    public void prepareSuccessView(SaveUserOutputData outputData) {
        taskbarViewModel.setState(new TaskbarState(outputData.getUsername(), SAVED_MESSAGE, ""));
        taskbarViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        taskbarViewModel.setState(taskbarViewModel.getState().withStatus("", errorMessage));
        taskbarViewModel.firePropertyChanged();
    }
}
