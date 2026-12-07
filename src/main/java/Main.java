import framework_and_drivers.external.ChessAPI;
import framework_and_drivers.external.FENConverter;
import framework_and_drivers.external.StockfishAPI;
import framework_and_drivers.GUI.View;
import framework_and_drivers.storage.FileGameDataAccess;
import framework_and_drivers.storage.SessionMemory;
import interface_adapters.AppInitializer;
import interface_adapters.board.BoardPresenter;
import interface_adapters.board.BoardViewModel;
import interface_adapters.board.load_game.LoadGameController;
import interface_adapters.board.navigate_game.NavigateController;
import interface_adapters.game_eval.EvaluatePositionController;
import interface_adapters.game_eval.GameEvalPresenter;
import interface_adapters.game_eval.GameEvalViewModel;
import interface_adapters.load.game_list.GamesListPresenter;
import interface_adapters.load.game_list.GamesListViewModel;
import interface_adapters.load.load_user.LoadUserController;
import interface_adapters.load.load_user.LoadUserPresenter;
import interface_adapters.load.load_user.LoadUserViewModel;
import interface_adapters.load.month_list.MonthListController;
import interface_adapters.load.month_list.MonthListPresenter;
import interface_adapters.load.month_list.MonthListViewModel;
import interface_adapters.player_cards.PlayerCardsPresenter;
import interface_adapters.player_cards.PlayerCardsViewModel;
import usecases.evaluate_position.EvaluatePositionInteractor;
import usecases.load_game.LoadGameInteractor;
import usecases.load_games_list.LoadGamesListInteractor;
import usecases.load_month_list.LoadMonthListInteractor;
import usecases.load_player_cards.LoadPlayerCardsInteractor;
import usecases.load_user.LoadUserInputData;
import usecases.load_user.LoadUserInteractor;
import usecases.navigate_game.NavigateGameInteractor;

import javax.swing.*;
import java.net.http.HttpClient;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // HttpClient
            HttpClient client = HttpClient.newHttpClient();

            // Utils
            FENConverter fenConverter = new FENConverter();

            // External
            ChessAPI chessAPI = new ChessAPI(fenConverter, client);
            StockfishAPI stockfishAPI = new StockfishAPI(client);

            // Memory
            SessionMemory sessionMemory = new SessionMemory();
            FileGameDataAccess gameDataAccess = new FileGameDataAccess("data");

            // View Models
            BoardViewModel navigateGameViewModel = new BoardViewModel();
            LoadUserViewModel loadUserViewModel = new LoadUserViewModel();
            MonthListViewModel monthListViewModel = new MonthListViewModel();
            GamesListViewModel gamesListViewModel = new GamesListViewModel();
            PlayerCardsViewModel playerCardsViewModel = new PlayerCardsViewModel();
            GameEvalViewModel gameEvalViewModel = new GameEvalViewModel();

            // Presenters
            MonthListPresenter monthListPresenter = new MonthListPresenter(monthListViewModel);
            LoadUserPresenter loadUserPresenter = new LoadUserPresenter(loadUserViewModel);
            BoardPresenter navigateGamePresenter = new BoardPresenter(navigateGameViewModel, fenConverter);
            GamesListPresenter gamesListPresenter = new GamesListPresenter(gamesListViewModel);
            PlayerCardsPresenter playerCardsPresenter = new PlayerCardsPresenter(playerCardsViewModel);
            GameEvalPresenter gameEvalPresenter = new GameEvalPresenter(gameEvalViewModel);

            // Interactors
            EvaluatePositionInteractor evaluatePositionInteractor = new EvaluatePositionInteractor(gameEvalPresenter, stockfishAPI, sessionMemory);
            NavigateGameInteractor navigateGameInteractor = new NavigateGameInteractor(navigateGamePresenter, sessionMemory, sessionMemory);
            LoadPlayerCardsInteractor loadPlayerCardsInteractor = new LoadPlayerCardsInteractor(playerCardsPresenter, chessAPI, sessionMemory);
            LoadGameInteractor loadGameInteractor = new LoadGameInteractor(navigateGameInteractor, loadPlayerCardsInteractor, sessionMemory, sessionMemory);
            LoadMonthListInteractor loadMonthListInteractor = new LoadMonthListInteractor(monthListPresenter);
            LoadGamesListInteractor loadGamesListInteractor = new LoadGamesListInteractor(sessionMemory, sessionMemory, gamesListPresenter);
            LoadUserInteractor loadUserRemoteInteractor = new LoadUserInteractor(loadMonthListInteractor, loadGamesListInteractor, loadUserPresenter, chessAPI, sessionMemory, sessionMemory);
            LoadUserInteractor loadUserLocalInteractor = new LoadUserInteractor(loadMonthListInteractor, loadGamesListInteractor, loadUserPresenter, gameDataAccess, sessionMemory, sessionMemory);


            // Controllers
            NavigateController navigateController = new NavigateController(navigateGameInteractor);
            LoadGameController gameLoadController = new LoadGameController(loadGameInteractor);
            MonthListController monthListController = new MonthListController(loadGamesListInteractor);
            LoadUserController userLoadController = new LoadUserController(loadUserRemoteInteractor);
            EvaluatePositionController evaluateController = new EvaluatePositionController(evaluatePositionInteractor);

            // Views
            View view = new View(navigateGameViewModel,
                    loadUserViewModel,
                    monthListViewModel,
                    gamesListViewModel,
                    playerCardsViewModel,
                    gameEvalViewModel);
            view.setControllers(userLoadController,
                    gameLoadController,
                    monthListController,
                    navigateController,
                    evaluateController);

            // Start the app
            AppInitializer appInitializer = new AppInitializer(view, gameDataAccess, loadUserLocalInteractor, navigateGameInteractor);
            appInitializer.start();
        });
    }
}
