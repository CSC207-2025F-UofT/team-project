package usecases.load_user;

import entities.ChessGame;
import usecases.api_interfaces.IChessRepo;
import usecases.load_games_list.LoadGamesListInputBoundary;
import usecases.storage_interfaces.IGameArchiveStorage;
import usecases.storage_interfaces.IUserStorage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class LoadUserInteractor implements LoadUserInputBoundary {
    private final IChessRepo chessRepo;
    private final IGameArchiveStorage storage;
    private final LoadGamesListInputBoundary loadMonthlyGamesInteractor;
    private final LoadUserOutputBoundary presenter;
    private final IUserStorage userStorage;

    public LoadUserInteractor(LoadUserOutputBoundary presenter,
                              LoadGamesListInputBoundary loadMonthlyGamesInteractor,
                              IChessRepo chessRepo,
                              IGameArchiveStorage storage,
                              IUserStorage userStorage) {
        this.loadMonthlyGamesInteractor = loadMonthlyGamesInteractor;
        this.chessRepo = chessRepo;
        this.storage = storage;
        this.presenter = presenter;
        this.userStorage = userStorage;
    }

    @Override
    public void execute(String username) {
        if (username.equalsIgnoreCase(userStorage.getUsername())) {
            presenter.setMonthList(new LoadUserOutputData(new ArrayList<>(), false, true));
            return;
        }
        ArrayList<ChessGame> games = chessRepo.getGames(username);
        if (games.isEmpty()) {
            presenter.setMonthList(new LoadUserOutputData(new ArrayList<>(), false, false));
            return;
        }
        HashMap<String, List<ChessGame>> gamesByMonth = new HashMap<>(
                games.stream().collect(Collectors.groupingBy(ChessGame::getDate))
        );
        this.storage.setGames(gamesByMonth);
        ArrayList<String> monthList = new ArrayList<>(gamesByMonth.keySet());
        monthList.sort(null);
        loadMonthlyGamesInteractor.execute(monthList.get(0));
        userStorage.setUsername(username);
        presenter.setMonthList(new LoadUserOutputData(monthList, true, false));
    }
}
