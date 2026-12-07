package interface_adapters;

import framework_and_drivers.GUI.View;
import usecases.load_user.LoadUserInputBoundary;
import usecases.load_user.LoadUserInputData;
import usecases.navigate_game.NavigateGameInteractor;
import usecases.storage_interfaces.IGameDataAccess;

public class AppInitializer {
    private final View view;
    private final IGameDataAccess gameDataAccess;
    private final LoadUserInputBoundary loadUserLocalInteractor;
    private final NavigateGameInteractor navigateGameInteractor;

    public AppInitializer(View view, IGameDataAccess gameDataAccess, LoadUserInputBoundary loadUserLocalInteractor, NavigateGameInteractor navigateGameInteractor) {
        this.view = view;
        this.gameDataAccess = gameDataAccess;
        this.loadUserLocalInteractor = loadUserLocalInteractor;
        this.navigateGameInteractor = navigateGameInteractor;
    }

    public void start() {
        // Trigger interactor to initially populate the squares
        navigateGameInteractor.setMove(0);

        // Reopen the last user from the previous session, using their saved games
        loadUserLocalInteractor.execute(new LoadUserInputData(gameDataAccess.getLastUsername()));

        view.show();
    }
}
