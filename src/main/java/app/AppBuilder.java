package app;

import data_access.MongoUserDataAccessObject;
import interface_adapter.ViewManagerModel;
import interface_adapter.friends.FriendsController;
import interface_adapter.friends.FriendsPresenter;
import interface_adapter.friends.FriendsViewModel;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.leaderboard.LeaderboardPresenter;
import interface_adapter.leaderboard.LeaderboardState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.load_friends.LoadFriendsInputBoundary;
import use_case.load_friends.LoadFriendsInteractor;
import use_case.respond_friend_request.RespondFriendRequestInputBoundary;
import use_case.respond_friend_request.RespondFriendRequestInteractor;
import use_case.send_friend_request.SendFriendRequestInputBoundary;
import use_case.send_friend_request.SendFriendRequestInteractor;
import use_case.leaderboard.LeaderboardInputBoundary;
import use_case.leaderboard.LeaderboardInteractor;
import use_case.leaderboard.LeaderboardOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import view.FriendsView;
import view.LeaderboardView;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;
import data_access.TNoodleScrambleProvider;
import data_access.MongoDailyScrambleProvider;
import data_access.MongoSolveDataAccessObject;
import data_access.MongoLeaderboardDataAccessObject;
import data_access.MongoFriendsDataAccessObject;
import interface_adapter.daily_scramble.DailyScrambleController;
import interface_adapter.daily_scramble.DailyScramblePresenter;
import interface_adapter.daily_scramble.DailyScrambleViewModel;
import use_case.DailyScrambleProvider;
import use_case.load_scramble.LoadScrambleInputBoundary;
import use_case.load_scramble.LoadScrambleInteractor;
import use_case.submit_solve.SubmitSolveInputBoundary;
import use_case.submit_solve.SubmitSolveInteractor;
import view.DailyScrambleView;
import data_access.MongoPastTimesDataAccessObject;
import interface_adapter.past_times.PastTimesController;
import interface_adapter.past_times.PastTimesPresenter;
import interface_adapter.past_times.PastTimesViewModel;
import use_case.view_past_times.ViewPastTimesInputBoundary;
import use_case.view_past_times.ViewPastTimesInteractor;
import use_case.view_past_times.ViewPastTimesOutputBoundary;
import view.PastTimesView;
import java.time.Clock;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel views = new JPanel(cardLayout);

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final SignupViewModel signupViewModel = new SignupViewModel();
    private final LoggedInViewModel loggedInViewModel = new LoggedInViewModel();
    private final DailyScrambleViewModel dailyScrambleViewModel = new DailyScrambleViewModel();
    private final LeaderboardState leaderboardState = new LeaderboardState();
    private final FriendsViewModel friendsViewModel = new FriendsViewModel();
    private final PastTimesViewModel pastTimesViewModel = new PastTimesViewModel();
    private final FriendsViewModel friendsViewModel = new FriendsViewModel();

    private final MongoUserDataAccessObject userDataAccess = new MongoUserDataAccessObject();

    private LeaderboardController leaderboardController;
    private LoginController loginController;
    private SignupController signupController;
    private LogoutController logoutController;
    private DailyScrambleController dailyScrambleController;
    private FriendsController friendsController;
    private PastTimesController pastTimesController;
    private FriendsController friendsController;

    public AppBuilder() {
        // Must exist before any view is shown. It listens to viewManagerModel.
        new ViewManager(views, cardLayout, viewManagerModel);
    }

    public AppBuilder addLoginUseCase() {
        LoginOutputBoundary presenter = new LoginPresenter(loginViewModel, loggedInViewModel, viewManagerModel);
        LoginInputBoundary interactor = new LoginInteractor(userDataAccess, presenter);
        loginController = new LoginController(interactor);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        SignupOutputBoundary presenter =
                new SignupPresenter(signupViewModel, loginViewModel, viewManagerModel);
        SignupInputBoundary interactor = new SignupInteractor(userDataAccess, presenter);
        signupController = new SignupController(interactor);
        return this;
    }

    public AppBuilder addLogoutUseCase() {
        LogoutOutputBoundary presenter =
                new LogoutPresenter(loggedInViewModel, loginViewModel, viewManagerModel);
        LogoutInputBoundary interactor = new LogoutInteractor(userDataAccess, presenter);
        logoutController = new LogoutController(interactor);
        return this;
    }

    public AppBuilder addLoginView() {
        LoginView loginView = new LoginView(loginViewModel, loginController);
        views.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addDailyScrambleUseCase() {
        MongoSolveDataAccessObject solveDataAccess =
                new MongoSolveDataAccessObject(userDataAccess::getCurrentUsername);
        DailyScrambleProvider scrambleProvider =
                new MongoDailyScrambleProvider(new TNoodleScrambleProvider());
        Clock clock = Clock.systemDefaultZone();

        DailyScramblePresenter presenter =
                new DailyScramblePresenter(dailyScrambleViewModel, viewManagerModel);
        LoadScrambleInputBoundary loadScrambleInteractor =
                new LoadScrambleInteractor(solveDataAccess, scrambleProvider, presenter, clock);
        SubmitSolveInputBoundary submitSolveInteractor =
                new SubmitSolveInteractor(solveDataAccess, scrambleProvider, presenter, clock);
        dailyScrambleController =
                new DailyScrambleController(loadScrambleInteractor, submitSolveInteractor);
        return this;
    }

    public AppBuilder addSignupView() {
        views.add(new SignupView(signupViewModel, signupController), SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        views.add(new LoggedInView(loggedInViewModel, logoutController, dailyScrambleController,
                        () -> viewManagerModel.setActiveView(LeaderboardView.VIEW_NAME),
                        pastTimesController,
                        () -> viewManagerModel.setActiveView(FriendsViewModel.VIEW_NAME)),
                LoggedInViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addDailyScrambleView() {
        views.add(new DailyScrambleView(dailyScrambleViewModel, dailyScrambleController),
                DailyScrambleViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLeaderboardUseCase() {
        LeaderboardOutputBoundary presenter = new LeaderboardPresenter(leaderboardState);
        LeaderboardInputBoundary interactor =
                new LeaderboardInteractor(new MongoLeaderboardDataAccessObject(), presenter);
        leaderboardController = new LeaderboardController(interactor);
        return this;
    }

    public AppBuilder addLeaderboardView() {
        views.add(new LeaderboardView(leaderboardController, leaderboardState,
                        userDataAccess::getCurrentUsername,
                        () -> viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME)),
                LeaderboardView.VIEW_NAME);
        return this;
    }

    public AppBuilder addFriendsUseCase() {
        MongoFriendsDataAccessObject friendsDataAccess =
                new MongoFriendsDataAccessObject(userDataAccess::getCurrentUsername);
        FriendsPresenter presenter = new FriendsPresenter(friendsViewModel);
        Clock clock = Clock.systemDefaultZone();

        LoadFriendsInputBoundary loadInteractor =
                new LoadFriendsInteractor(friendsDataAccess, presenter, clock);
        SendFriendRequestInputBoundary sendInteractor =
                new SendFriendRequestInteractor(friendsDataAccess, presenter);
        RespondFriendRequestInputBoundary respondInteractor =
                new RespondFriendRequestInteractor(friendsDataAccess, presenter);
        friendsController = new FriendsController(loadInteractor, sendInteractor, respondInteractor);
        return this;
    }

    public AppBuilder addFriendsView() {
        views.add(new FriendsView(friendsViewModel, friendsController,
                        () -> viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME)),
                FriendsViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addFriendsUseCase() {
        MongoFriendsDataAccessObject friendsDataAccess =
                new MongoFriendsDataAccessObject(userDataAccess::getCurrentUsername);
        FriendsPresenter presenter = new FriendsPresenter(friendsViewModel);
        Clock clock = Clock.systemDefaultZone();

        LoadFriendsInputBoundary loadInteractor =
                new LoadFriendsInteractor(friendsDataAccess, presenter, clock);
        SendFriendRequestInputBoundary sendInteractor =
                new SendFriendRequestInteractor(friendsDataAccess, presenter);
        RespondFriendRequestInputBoundary respondInteractor =
                new RespondFriendRequestInteractor(friendsDataAccess, presenter);
        friendsController = new FriendsController(loadInteractor, sendInteractor, respondInteractor);
        return this;
    }

    public AppBuilder addFriendsView() {
        views.add(new FriendsView(friendsViewModel, friendsController,
                        () -> viewManagerModel.setActiveView(LoggedInViewModel.VIEW_NAME)),
                FriendsViewModel.VIEW_NAME);
    public AppBuilder addPastTimesUseCase() {
        MongoPastTimesDataAccessObject pastTimesDataAccess =
                new MongoPastTimesDataAccessObject(userDataAccess::getCurrentUsername);
        ViewPastTimesOutputBoundary presenter = new PastTimesPresenter(pastTimesViewModel, viewManagerModel);
        ViewPastTimesInputBoundary interactor =
                new ViewPastTimesInteractor(pastTimesDataAccess, presenter, Clock.systemDefaultZone());
        pastTimesController = new PastTimesController(interactor);
        return this;
    }

    public AppBuilder addPastTimesView() {
        views.add(new PastTimesView(pastTimesViewModel, pastTimesController), PastTimesViewModel.VIEW_NAME);
        return this;
    }

    public JFrame build() {
        JFrame frame = new JFrame("CUBLE");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(views);
        frame.setSize(700, 500);
        frame.setLocationRelativeTo(null);

        viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
        return frame;
    }
}