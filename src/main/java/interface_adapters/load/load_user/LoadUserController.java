package interface_adapters.load.load_user;

import usecases.load_user.LoadUserInputBoundary;

public class LoadUserController {
    private final LoadUserInputBoundary loadUserArchivesInteractor;

    public LoadUserController(LoadUserInputBoundary loadUserArchivesInteractor) {
        this.loadUserArchivesInteractor = loadUserArchivesInteractor;
    }

    public void accept(String username) {
        loadUserArchivesInteractor.execute(username);
    }

    /**
     * Loads the last user from the previous session, if there is one.
     */
    public void loadLastUser() {
        loadUserArchivesInteractor.loadLastUser();
    }
}
