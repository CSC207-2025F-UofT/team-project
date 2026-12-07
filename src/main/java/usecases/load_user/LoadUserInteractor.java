package usecases.load_user;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.load_games_list.LoadGamesListInputBoundary;
import usecases.load_month_list.LoadMonthListInputBoundary;
import usecases.load_month_list.LoadMonthListInputData;
import usecases.storage_interfaces.IGameArchiveStorage;
import usecases.storage_interfaces.IGameDataAccess;
import usecases.storage_interfaces.IUserStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LoadUserInteractor implements LoadUserInputBoundary {
    private final LoadMonthListInputBoundary loadMonthListInteractor;
    private final LoadGamesListInputBoundary loadGamesListInteractor;
    private final LoadUserOutputBoundary presenter;
    private final IChessRepo chessRepo;
    private final IGameArchiveStorage storage;
    private final IUserStorage userStorage;
    private final IGameDataAccess gameDataAccess;

    public LoadUserInteractor(LoadMonthListInputBoundary loadMonthListInteractor,
                              LoadGamesListInputBoundary loadGamesListInteractor, LoadUserOutputBoundary presenter,
                              IChessRepo combinedRepo, IGameArchiveStorage storage, IUserStorage userStorage,
                              IGameDataAccess gameDataAccess) {
        this.loadMonthListInteractor = loadMonthListInteractor;
        this.loadGamesListInteractor = loadGamesListInteractor;
        this.presenter = presenter;
        this.chessRepo = combinedRepo;
        this.storage = storage;
        this.userStorage = userStorage;
        this.gameDataAccess = gameDataAccess;
    }

    @Override
    public void execute(LoadUserInputData inputData) {
        String username = inputData.getUsername();
        if (username.equalsIgnoreCase(userStorage.getUsername())) {
            loadMonthListInteractor.execute(new LoadMonthListInputData(true));
            presenter.userLoaded(new LoadUserOutputData("User already loaded", username, false, true));
            return;
        }

        ArrayList<ChessGame> games = chessRepo.getGames(username);
        boolean isMemory = chessRepo.getSource().equalsIgnoreCase("Memory");

        if (games.isEmpty()) {
            loadMonthListInteractor.execute(new LoadMonthListInputData(true));
            presenter.userLoaded(new LoadUserOutputData(isMemory ? "" : "User not found",username,  false, false));
            return;
        }

        HashMap<String, List<ChessGame>> gamesByMonth = new HashMap<>(
                games.stream().collect(Collectors.groupingBy(ChessGame::getDate))
        );
        ArrayList<String> monthList = new ArrayList<>(gamesByMonth.keySet());

        storage.setGames(gamesByMonth);
        userStorage.setUsername(username);

        loadMonthListInteractor.execute(new LoadMonthListInputData(monthList));
        loadGamesListInteractor.execute(monthList.get(0));

        boolean saved = true;
        if (!isMemory) {
            saved = gameDataAccess.saveGames(username, games);
            gameDataAccess.saveLastUsername(username);
        }

        presenter.userLoaded(new LoadUserOutputData(isMemory ?
                "Loaded from saved games" :
                "Downloaded from " + chessRepo.getSource() + (saved ?
                        " and saved" :
                        ", save failed"),
                username, true, false));
    }
}
