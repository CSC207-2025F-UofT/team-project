package usecases.load_user;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.load_games_list.LoadGamesListInputBoundary;
import usecases.load_month_list.LoadMonthListInputBoundary;
import usecases.load_month_list.LoadMonthListInputData;
import usecases.storage_interfaces.IGameArchiveStorage;
import usecases.storage_interfaces.IUserStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LoadUserInteractor implements LoadUserInputBoundary {
    private final LoadMonthListInputBoundary loadMonthListInteractor;
    private final LoadGamesListInputBoundary loadGamesListInteractor;
    private final IChessRepo chessRepo;
    private final IGameArchiveStorage storage;
    private final IUserStorage userStorage;
    private final LoadUserOutputBoundary presenter;

    public LoadUserInteractor(LoadMonthListInputBoundary loadMonthListInteractor,
                              LoadGamesListInputBoundary loadGamesListInteractor, LoadUserOutputBoundary presenter,
                              IChessRepo chessRepo, IGameArchiveStorage storage, IUserStorage userStorage) {
        this.loadMonthListInteractor = loadMonthListInteractor;
        this.loadGamesListInteractor = loadGamesListInteractor;
        this.presenter = presenter;
        this.chessRepo = chessRepo;
        this.storage = storage;
        this.userStorage = userStorage;
    }


    @Override
    public void execute(LoadUserInputData inputData) {
        String username = inputData.getUsername();
        if (username.equalsIgnoreCase(userStorage.getUsername())) {
            loadMonthListInteractor.execute(new LoadMonthListInputData(true));
            presenter.userLoaded(new LoadUserOutputData("User already loaded", true, true));
            return;
        }

        ArrayList<ChessGame> games = chessRepo.getGames(username);
        if (games.isEmpty()) {
            loadMonthListInteractor.execute(new LoadMonthListInputData(true));
            presenter.userLoaded(new LoadUserOutputData("User not found", false, false));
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

        if(chessRepo.getSource().equalsIgnoreCase("Memory")) {
            presenter.userLoaded(new LoadUserOutputData("Loaded from saved games", true, false));
        } else {
            presenter.userLoaded(new LoadUserOutputData("Downloaded from " + chessRepo.getSource() + " and saved", true, false));
        }
    }
}
