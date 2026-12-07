package interface_adapters.load.load_user;

import usecases.load_user.LoadUserOutputBoundary;
import usecases.load_user.LoadUserOutputData;

public class LoadUserPresenter implements LoadUserOutputBoundary {
    private final LoadUserViewModel viewModel;

    public LoadUserPresenter(LoadUserViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void userLoaded(LoadUserOutputData outputData) {
        viewModel.getState().setFailFlag(!outputData.isSuccess());
        viewModel.getState().setMessage(outputData.getMessage());
        viewModel.getState().setSameUser(outputData.isSameUser());
        viewModel.getState().setUsername(outputData.getUsername());

        viewModel.notifyStateChanged();
    }
}
