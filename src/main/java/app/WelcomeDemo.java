package app;

import java.awt.CardLayout;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import data_access.*;
import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameViewModel;
import interface_adapter.submit_guess.ResultsViewModel;
import interface_adapter.submit_guess.SubmitGuessController;
import interface_adapter.submit_guess.SubmitGuessPresenter;
import interface_adapter.submit_guess.SubmitGuessViewModel;

import use_case.submit_guess.SubmitGuessInteractor;
import view.*;
import entity.PlayerFactory;
import interface_adapter.make_new_player.NewPlayerController;
import interface_adapter.make_new_player.NewPlayerPresenter;
import interface_adapter.make_new_player.NewPlayerViewModel;
import interface_adapter.welcome_menu.WelcomeViewModel;
import use_case.make_new_player.NewPlayerInteractor;

public class WelcomeDemo {

    private static final int MAP_IMAGE_SIZE = 600;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // View models
            final ViewManagerModel viewManagerModel = new ViewManagerModel();
            final NewPlayerViewModel newPlayerViewModel = new NewPlayerViewModel();
            final WelcomeViewModel welcomeViewModel = new WelcomeViewModel();
            final SubmitGuessViewModel submitGuessViewModel = new SubmitGuessViewModel();
            final ResultsViewModel resultsViewModel = new ResultsViewModel();
            final GameViewModel gameViewModel = new GameViewModel();

            // Views
            final NewPlayerView newPlayerView = new NewPlayerView(newPlayerViewModel);
            final WelcomeView welcomeView = new WelcomeView(welcomeViewModel);
            final SubmitGuessView submitGuessView = new SubmitGuessView(submitGuessViewModel);
            final ResultsView resultsView = new ResultsView(resultsViewModel);

            // Use case wiring
            final PlayerFactory playerFactory = new PlayerFactory();
            final PlayerDataAccessObject dao = new PlayerDataAccessObject("UserDatabase.db");
            final NewPlayerPresenter presenter =
                    new NewPlayerPresenter(viewManagerModel, newPlayerViewModel, welcomeViewModel);
            final NewPlayerInteractor interactor =
                    new NewPlayerInteractor(dao, presenter, playerFactory);
            newPlayerView.setNewPlayerController(new NewPlayerController(interactor));

            final CityDataAccessInterface cityData = new JSONCityDataAccessObject("src/main/resources/data"+
              "/answer_cities.json", "src/main/resources/data/guessable_cities.json");
            final GameDataAccessObject gameDAO = new GameDataAccessObject(cityData);

            final SubmitGuessPresenter guessPresenter = new SubmitGuessPresenter(viewManagerModel
              , submitGuessViewModel, resultsViewModel);
            final SubmitGuessInteractor guessInteractor = new SubmitGuessInteractor(gameDAO,
              guessPresenter);
            submitGuessView.setController(new SubmitGuessController(guessInteractor));

            // Card layout holding both views
            final CardLayout cardLayout = new CardLayout();
            final JPanel views = new JPanel(cardLayout);
            views.add(newPlayerView, newPlayerView.getViewName());
            views.add(welcomeView, welcomeView.getViewName());
            views.add(submitGuessView, SubmitGuessViewModel.VIEW_NAME);
            views.add(resultsView, ResultsViewModel.VIEW_NAME);

            new ViewManager(views, cardLayout, viewManagerModel);

            viewManagerModel.setState(newPlayerView.getViewName());
            viewManagerModel.notifyViewChanged();

            final JFrame frame = new JFrame("CityGuesser");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(views);
            frame.setMinimumSize(new java.awt.Dimension(300, 200));
            frame.pack();
            frame.setVisible(true);
        });
    }
}
