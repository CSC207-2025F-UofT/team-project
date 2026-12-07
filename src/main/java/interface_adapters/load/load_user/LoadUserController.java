package interface_adapters.load.load_user;

import usecases.load_user.LoadUserInputBoundary;
import usecases.load_user.LoadUserInputData;

public class LoadUserController {
    private final LoadUserInputBoundary loadUserInteractor;

    public LoadUserController(LoadUserInputBoundary loadUserInteractor) {
        this.loadUserInteractor = loadUserInteractor;
    }

    public void accept(String username) {
        loadUserInteractor.execute(new LoadUserInputData(username));
    }
}
