package app;

import data_access.InMemoryDataAccessObject;
import data_access.DatabaseDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.game_running.*;
import interface_adapter.game_summary.GameSummaryViewModel;
import use_case.load_question.LoadQuestionInputBoundary;
import use_case.load_question.LoadQuestionInteractor;
import use_case.load_question.LoadQuestionOutputBoundary;
import use_case.log_input.LogInputInputBoundary;
import use_case.log_input.LogInputInteractor;
import use_case.log_input.LogInputOutputBoundary;
import use_case.question_input.QuestionInputInputBoundary;
import use_case.question_input.QuestionInputInteractor;
import use_case.question_input.QuestionInputOutputBoundary;
import interface_adapter.create_teams.CreateTeamViewModel;
import interface_adapter.create_teams.StartGameController;
import interface_adapter.create_teams.StartGamePresenter;
import interface_adapter.add_question.AddQuestionController;
import interface_adapter.add_question.AddQuestionPresenter;
import interface_adapter.add_question.AddQuestionViewModel;
import interface_adapter.game_running.GameRunningViewModel;
import interface_adapter.game_running.LoadQuestionController;
import interface_adapter.game_running.LoadQuestionPresenter;
import use_case.add_question.AddQuestionInputBoundary;
import use_case.add_question.AddQuestionInteractor;
import use_case.add_question.AddQuestionOutputBoundary;
import interface_adapter.main_menu.MainMenuSwitchController;
import interface_adapter.main_menu.MainMenuSwitchPresenter;
import interface_adapter.main_menu.MainMenuViewModel;
import use_case.load_question.LoadQuestionInputBoundary;
import use_case.load_question.LoadQuestionInteractor;
import use_case.load_question.LoadQuestionOutputBoundary;
import use_case.main_menu_switch.MainMenuSwitchInputBoundary;
import use_case.main_menu_switch.MainMenuSwitchInteractor;
import use_case.main_menu_switch.MainMenuSwitchOutputBoundary;
import use_case.start_game.StartGameInputBoundary;
import use_case.start_game.StartGameInteractor;
import use_case.start_game.StartGameOutputBoundary;
import view.CreateTeamView;
import view.AddQuestionView;
import view.GameRunningView;
import view.GameSummaryView;
import view.ViewManager;
import view.MainMenuView;
import interface_adapter.track_score.TrackScoreController;
import interface_adapter.track_score.TrackScorePresenter;
import use_case.track_score.TrackScoreInputBoundary;
import use_case.track_score.TrackScoreInteractor;
import use_case.track_score.TrackScoreOutputBoundary;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    final DatabaseDataAccessObject dataAccessObject = new DatabaseDataAccessObject();

    // add your stuff here :)
    private GameRunningView gameRunningView;
    private GameRunningViewModel gameRunningViewModel;
    private GameSummaryView gameSummaryView;
    private GameSummaryViewModel gameSummaryViewModel;
    private CreateTeamView createTeamView;
    private CreateTeamViewModel createTeamViewModel;
    private MainMenuView mainMenuView;
    private MainMenuViewModel mainMenuViewModel;

    private AddQuestionView addQuestionView;
    private AddQuestionViewModel addQuestionViewModel;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    // add your view here
    public AppBuilder addGameRunningView() {
        gameRunningViewModel = new GameRunningViewModel();
        gameRunningView = new GameRunningView(gameRunningViewModel);
        cardPanel.add(gameRunningView, GameRunningViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addGameSummaryView() {
        gameSummaryViewModel = new GameSummaryViewModel();
        gameSummaryView = new GameSummaryView(gameSummaryViewModel);
        cardPanel.add(gameSummaryView, GameSummaryViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addCreateTeamView() {
        createTeamViewModel = new CreateTeamViewModel();
        createTeamView = new CreateTeamView(createTeamViewModel);
        cardPanel.add(createTeamView, CreateTeamViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addAddQuestionView() {
        addQuestionViewModel = new AddQuestionViewModel();
        addQuestionView = new AddQuestionView(addQuestionViewModel);
        cardPanel.add(addQuestionView, AddQuestionViewModel.VIEW_NAME);
        return this;
    }

    // ad your use case here >:)z
    public AppBuilder addMainMenuView() {
        mainMenuViewModel = new MainMenuViewModel();
        mainMenuView = new MainMenuView(mainMenuViewModel);
        cardPanel.add(mainMenuView, MainMenuViewModel.VIEW_NAME);
        return this;
    }

    // ad your use case here >:)
    public AppBuilder addLoadQuestionUseCase() {
        final LoadQuestionOutputBoundary loadQuestionOutputBoundary = new LoadQuestionPresenter(gameRunningViewModel);
        final LoadQuestionInputBoundary loadQuestionInteractor = new LoadQuestionInteractor(dataAccessObject, loadQuestionOutputBoundary);

        LoadQuestionController loadQuestionController = new LoadQuestionController(loadQuestionInteractor);
        gameRunningView.setLoadQuestionController(loadQuestionController);

        return this;
    }

    public AppBuilder addAddQuestionUseCase() {
        final AddQuestionOutputBoundary addQuestionOutputBoundary = new AddQuestionPresenter(addQuestionViewModel, viewManagerModel);
        final AddQuestionInputBoundary addQuestionInteractor = new AddQuestionInteractor(dataAccessObject, addQuestionOutputBoundary);

        AddQuestionController addQuestionController = new AddQuestionController(addQuestionInteractor);
        addQuestionView.setAddQuestionController(addQuestionController);
        return this;
    }

    public AppBuilder addQuestionInputUseCase() {
        final QuestionInputOutputBoundary questionInputOutputBoundary = new QuestionInputPresenter(viewManagerModel, gameRunningViewModel);
        final QuestionInputInputBoundary questionInputInteractor = new QuestionInputInteractor(dataAccessObject, questionInputOutputBoundary);

        QuestionInputController questionInputController = new QuestionInputController(questionInputInteractor);
        gameRunningView.setQuestionInputController(questionInputController);

        return this;
    }

    public AppBuilder addLogInputUseCase() {
        final LogInputOutputBoundary logInputOutputBoundary = new LogInputPresenter(gameSummaryViewModel, viewManagerModel);
        final LogInputInputBoundary logInputInteractor = new LogInputInteractor(dataAccessObject, logInputOutputBoundary);
        final StartGameOutputBoundary startGameOutputBoundary = new StartGamePresenter(viewManagerModel, createTeamViewModel, gameRunningViewModel);
        final StartGameInputBoundary startGameInteractor = new StartGameInteractor(dataAccessObject, startGameOutputBoundary);

        LogInputController logInputController = new LogInputController(logInputInteractor);
        gameRunningView.setLogInputController(logInputController);
        StartGameController startGameController = new StartGameController(startGameInteractor);
        createTeamView.setStartGameController(startGameController);

        return this;
    }

    public AppBuilder addStartGameUseCase() {
        final StartGameOutputBoundary startGameOutputBoundary = new StartGamePresenter(viewManagerModel, createTeamViewModel, gameRunningViewModel);
        final StartGameInputBoundary startGameInteractor = new StartGameInteractor(dataAccessObject, startGameOutputBoundary);

        StartGameController startGameController = new StartGameController(startGameInteractor);
        createTeamView.setStartGameController(startGameController);

        return this;
    }

    public AppBuilder addTrackScoreUseCase() {
        final TrackScoreOutputBoundary trackScoreOutputBoundary = new TrackScorePresenter(gameRunningViewModel);
        final TrackScoreInputBoundary trackScoreInteractor = new TrackScoreInteractor(dataAccessObject, trackScoreOutputBoundary);

        TrackScoreController trackScoreController = new TrackScoreController(trackScoreInteractor);
        gameRunningView.setTrackScoreController(trackScoreController);

        return this;
    }

    public AppBuilder addMainMenuSwitchUseCase() {
        final MainMenuSwitchOutputBoundary mainMenuSwitchOutputBoundary = new MainMenuSwitchPresenter(createTeamViewModel, gameSummaryViewModel, addQuestionViewModel, mainMenuViewModel, viewManagerModel);
        final MainMenuSwitchInputBoundary mainMenuSwitchInteractor = new MainMenuSwitchInteractor(mainMenuSwitchOutputBoundary);

        MainMenuSwitchController mainMenuSwitchController = new MainMenuSwitchController(mainMenuSwitchInteractor);
        mainMenuView.setMainMenuSwitchController(mainMenuSwitchController);
        addQuestionView.setMainMenuSwitchController(mainMenuSwitchController);
        gameRunningView.setMainMenuSwitchController(mainMenuSwitchController);
        gameSummaryView.setMainMenuSwitchController(mainMenuSwitchController);

        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Family Feud");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setSize(1000, 600);
        application.setResizable(false);

        application.add(cardPanel);

        viewManagerModel.setState(MainMenuViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }

}
