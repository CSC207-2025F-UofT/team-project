package app;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import data_access.CityDataAccessInterface;
import data_access.GameDataAccessObject;
import data_access.JSONCityDataAccessObject;
import data_access.MapboxImageProvider;
import data_access.PlayerDataAccessObject;
import entity.PlayerFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.check_stats.CheckStatsController;
import interface_adapter.check_stats.CheckStatsPresenter;
import interface_adapter.check_stats.CheckStatsViewModel;
import interface_adapter.finish_round.FinishRoundController;
import interface_adapter.finish_round.FinishRoundPresenter;
import interface_adapter.finish_round.FinishRoundViewModel;
import interface_adapter.game.GameViewModel;
import interface_adapter.game_flow.GameFlowMediator;
import interface_adapter.game_flow.GameMediator;
import interface_adapter.make_new_player.NewPlayerController;
import interface_adapter.make_new_player.NewPlayerPresenter;
import interface_adapter.make_new_player.NewPlayerViewModel;
import interface_adapter.start_round.StartRoundController;
import interface_adapter.start_round.StartRoundPresenter;
//import interface_adapter.submit_guess.ResultsViewModel;
import interface_adapter.submit_guess.SubmitGuessController;
import interface_adapter.submit_guess.SubmitGuessPresenter;
import interface_adapter.submit_guess.SubmitGuessViewModel;
import interface_adapter.welcomeMenu.WelcomeController;
import interface_adapter.welcomeMenu.WelcomePresenter;
import interface_adapter.welcomeMenu.WelcomeViewModel;
import use_case.check_stats.CheckStatsInteractor;
import use_case.finish_round.FinishRoundInteractor;
import use_case.make_new_player.NewPlayerInteractor;
import use_case.start_round.StartRoundInteractor;
import use_case.submit_guess.SubmitGuessInteractor;
import use_case.welcomeMenu.WelcomeInteractor;
import view.*;

/**
 * Entry point for the Birdle game
 */
public class Main {

    private static final int MAP_IMAGE_SIZE = 600;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // View models
            final ViewManagerModel viewManagerModel = new ViewManagerModel();
            final NewPlayerViewModel newPlayerViewModel = new NewPlayerViewModel();
            final WelcomeViewModel welcomeViewModel = new WelcomeViewModel();
            final SubmitGuessViewModel submitGuessViewModel = new SubmitGuessViewModel();
            final FinishRoundViewModel finishRoundViewModel = new FinishRoundViewModel();
            final GameViewModel gameViewModel = new GameViewModel();
            final CheckStatsViewModel checkStatsViewModel = new CheckStatsViewModel();

            // Data access
            final PlayerFactory playerFactory = new PlayerFactory();
            final PlayerDataAccessObject playerDAO = new PlayerDataAccessObject("UserDatabase.db");
            final CityDataAccessInterface cityData = new JSONCityDataAccessObject(
              "src/main/resources/data/answer_cities.json",
              "src/main/resources/data/guessable_cities.json");
            final GameDataAccessObject gameDAO = new GameDataAccessObject(cityData);

            String token = System.getenv("MAPBOX_ACCESS_TOKEN");
            if (token == null) {
                token = "";
            }
            final MapboxImageProvider imageProvider = new MapboxImageProvider(token, MAP_IMAGE_SIZE);

            // Use case 1: enter name
            final NewPlayerPresenter newPlayerPresenter =
              new NewPlayerPresenter(viewManagerModel, newPlayerViewModel, welcomeViewModel);
            final NewPlayerInteractor newPlayerInteractor =
              new NewPlayerInteractor(playerDAO, newPlayerPresenter, playerFactory);

            // Use case 2: start round
            final StartRoundPresenter startRoundPresenter = new StartRoundPresenter(gameViewModel);
            final StartRoundInteractor startRoundInteractor =
              new StartRoundInteractor(gameDAO, startRoundPresenter, imageProvider);
            final StartRoundController startRoundController = new StartRoundController(startRoundInteractor);

            // Welcome menu (Play)
            final WelcomePresenter welcomePresenter = new WelcomePresenter(viewManagerModel);
            final WelcomeInteractor welcomeInteractor =
              new WelcomeInteractor(welcomePresenter, startRoundInteractor);
            final WelcomeController welcomeController = new WelcomeController(welcomeInteractor);

            // Use case 4: finish round
            final FinishRoundPresenter finishRoundPresenter =
                    new FinishRoundPresenter(finishRoundViewModel, viewManagerModel);
            final FinishRoundInteractor finishRoundInteractor = new FinishRoundInteractor(playerDAO, finishRoundPresenter);
            final FinishRoundController finishRoundController = new FinishRoundController(finishRoundInteractor);

            // Use case 5: check stats (needs PlayerDataAccessObject to implement CheckStatsDataAccessInterface)
            final CheckStatsPresenter checkStatsPresenter =
              new CheckStatsPresenter(viewManagerModel, checkStatsViewModel);
            final CheckStatsInteractor checkStatsInteractor =
              new CheckStatsInteractor(playerDAO, checkStatsPresenter);
            final CheckStatsController checkStatsController = new CheckStatsController(checkStatsInteractor);

            // Mediator: decides what happens next between the use cases and screens
            final GameMediator mediator = new GameFlowMediator(viewManagerModel, welcomeViewModel,
                    welcomeController, finishRoundController, checkStatsController);

            // Use case 3: submit guess (tells the mediator when the round is over)
            final SubmitGuessPresenter guessPresenter =
                    new SubmitGuessPresenter(submitGuessViewModel, gameViewModel, mediator);
            final SubmitGuessInteractor guessInteractor = new SubmitGuessInteractor(gameDAO, guessPresenter, imageProvider);
            final SubmitGuessController submitGuessController = new SubmitGuessController(guessInteractor);

            // Views
            final NewPlayerView newPlayerView = new NewPlayerView(newPlayerViewModel);
            final WelcomeView welcomeView = new WelcomeView(welcomeViewModel);
            final GameView gameView = new GameView(
              gameViewModel, startRoundController, submitGuessController, MAP_IMAGE_SIZE);
            final SubmitGuessView submitGuessView = new SubmitGuessView(submitGuessViewModel);
            // final ResultsView resultsView = new ResultsView(resultsViewModel);
            final FinishRoundView finishRoundView = new FinishRoundView(finishRoundViewModel);
            final CheckStatsView checkStatsView = new CheckStatsView(checkStatsViewModel);

            // Connect controllers to views
            newPlayerView.setNewPlayerController(new NewPlayerController(newPlayerInteractor));
            welcomeView.setWelcomeController(welcomeController);

            finishRoundView.setStartRoundController(startRoundController);
            finishRoundView.setCheckStatsController(checkStatsController);


            welcomeView.setCheckStatsController(checkStatsController);
            checkStatsView.setCheckStatsController(checkStatsController);
            submitGuessView.setController(submitGuessController);

            // Card layout holding all views
            final CardLayout cardLayout = new CardLayout();
            final JPanel views = new JPanel(cardLayout);
            views.add(newPlayerView, newPlayerView.getViewName());
            views.add(welcomeView, welcomeView.getViewName());
            views.add(gameView, GameViewModel.VIEW_NAME);
            views.add(submitGuessView, SubmitGuessViewModel.VIEW_NAME);
            views.add(finishRoundView, FinishRoundViewModel.VIEW_NAME);
            views.add(checkStatsView, checkStatsView.getViewName());

            new ViewManager(views, cardLayout, viewManagerModel);

            viewManagerModel.setState(newPlayerView.getViewName());
            viewManagerModel.notifyViewChanged();

            final JFrame frame = new JFrame("Birdle");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(views);
            frame.pack();
            frame.setVisible(true);
        });
    }
}
