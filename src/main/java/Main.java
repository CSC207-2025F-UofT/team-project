import framework_and_drivers.external.ChessAPI;
import framework_and_drivers.external.FENConverter;
import framework_and_drivers.external.StockfishAPI;
import framework_and_drivers.gui.View;
import framework_and_drivers.storage.SessionMemory;
import interface_adapters.board.BoardPresenter;
import interface_adapters.board.BoardViewModel;
import interface_adapters.board.load_game.LoadGameController;
import interface_adapters.board.navigate_game.NavigateController;
import interface_adapters.game_eval.GameEvalPresenter;
import interface_adapters.game_eval.GameEvalViewModel;
import interface_adapters.load.game_list.GamesListPresenter;
import interface_adapters.load.game_list.GamesListViewModel;
import interface_adapters.load.load_user.LoadUserController;
import interface_adapters.load.month_list.MonthListController;
import interface_adapters.load.month_list.MonthListPresenter;
import interface_adapters.load.month_list.MonthListViewModel;
import interface_adapters.player_cards.PlayerCardsPresenter;
import interface_adapters.player_cards.PlayerCardsViewModel;
import usecases.evaluate_position.EvaluatePositionInteractor;
import usecases.load_game.LoadGameInteractor;
import usecases.load_games_list.LoadGamesListInteractor;
import usecases.load_player_cards.LoadPlayerCardsInteractor;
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

            // View Models
            BoardViewModel navigateGameViewModel = new BoardViewModel();
            MonthListViewModel monthListViewModel = new MonthListViewModel();
            GamesListViewModel gamesListViewModel = new GamesListViewModel();
            PlayerCardsViewModel playerCardsViewModel = new PlayerCardsViewModel();
            GameEvalViewModel gameEvalViewModel = new GameEvalViewModel();

            // Presenters
            MonthListPresenter monthListPresenter = new MonthListPresenter(monthListViewModel);
            BoardPresenter navigateGamePresenter = new BoardPresenter(navigateGameViewModel, fenConverter);
            GamesListPresenter gamesListPresenter = new GamesListPresenter(gamesListViewModel);
            PlayerCardsPresenter playerCardsPresenter = new PlayerCardsPresenter(playerCardsViewModel);
            GameEvalPresenter gameEvalPresenter = new GameEvalPresenter(gameEvalViewModel);

            // Interactors
            EvaluatePositionInteractor evaluatePositionInteractor = new EvaluatePositionInteractor(gameEvalPresenter, stockfishAPI);
            NavigateGameInteractor navigateGameInteractor = new NavigateGameInteractor(evaluatePositionInteractor, navigateGamePresenter, sessionMemory, sessionMemory);
            LoadPlayerCardsInteractor loadPlayerCardsInteractor = new LoadPlayerCardsInteractor(playerCardsPresenter, chessAPI, sessionMemory);
            LoadGameInteractor loadGameInteractor = new LoadGameInteractor(navigateGameInteractor, loadPlayerCardsInteractor, sessionMemory, sessionMemory);
            LoadGamesListInteractor loadGamesListInteractor = new LoadGamesListInteractor(sessionMemory, sessionMemory, gamesListPresenter);
            LoadUserInteractor loadUserArchivesInteractor = new LoadUserInteractor(monthListPresenter, loadGamesListInteractor, chessAPI, sessionMemory, sessionMemory);

            // Controllers
            NavigateController navigateController = new NavigateController(navigateGameInteractor);
            LoadGameController gameLoadController = new LoadGameController(loadGameInteractor);
            MonthListController monthListController = new MonthListController(loadGamesListInteractor);
            LoadUserController userLoadController = new LoadUserController(loadUserArchivesInteractor);

            // Views
            View view = new View(navigateGameViewModel,
                    monthListViewModel,
                    gamesListViewModel,
                    playerCardsViewModel,
                    gameEvalViewModel);
            view.setControllers(userLoadController,
                    monthListController,
                    gameLoadController,
                    navigateController);

            // Trigger interactor to initially populate the squares
            navigateController.setMove(0);

            view.show();
        });
    }
}
