package app;

import entity.Route;
import entity.User;
import interface_adapter.add_waypoint.AddWaypointController;
import interface_adapter.add_waypoint.AddWaypointPresenter;
import use_case.add_friend.AddFriendDataAccessInterface;
import use_case.add_friend.AddFriendInteractor;
import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInteractor;
import use_case.add_waypoint.AddWaypointOutputBoundary;
import use_case.list_friends.ListFriendsDataAccessInterface;
import use_case.list_friends.ListFriendsInteractor;
import use_case.login.LoginInteractor;
import use_case.login.LoginUserDataAccessInterface;
import use_case.search_users.SearchUsersDataAccessInterface;
import use_case.search_users.SearchUsersInteractor;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupUserDataAccessInterface;
import use_case.view_stats.ViewStatsDataAccessInterface;
import use_case.view_stats.ViewStatsInteractor;
import views.FriendsView;
import views.LandingView;
import views.LoginView;
import views.MapView;
import views.StatsView;

import javax.swing.*;
import java.awt.*;

// Builds the application and switches between its screens:
// Login -> Landing -> Map / Stats / Friends (each with a Back button).
public class AppBuilder {

    private static final String APP_NAME = "StravaClone";

    private final JFrame application = new JFrame(APP_NAME);
    private final Route plannedRoute = new Route("Untitled route");
    private MapView mapView;
    private SignupInteractor signupInteractor;
    private LoginInteractor loginInteractor;
    private SearchUsersInteractor searchUsersInteractor;
    private AddFriendInteractor addFriendInteractor;
    private ListFriendsInteractor listFriendsInteractor;
    private ViewStatsInteractor viewStatsInteractor;

    public AppBuilder addMapView() {
        mapView = new MapView();
        return this;
    }

    public AppBuilder addAddWaypointUseCase() {
        final AddWaypointOutputBoundary presenter = new AddWaypointPresenter();
        final AddWaypointInputBoundary interactor = new AddWaypointInteractor(plannedRoute, presenter);
        mapView.setAddWaypointController(new AddWaypointController(interactor));
        return this;
    }

    public AppBuilder addSignupUseCase(SignupUserDataAccessInterface userDataAccess) {
        signupInteractor = new SignupInteractor(userDataAccess);
        return this;
    }

    public AppBuilder addLoginUseCase(LoginUserDataAccessInterface userDataAccess) {
        loginInteractor = new LoginInteractor(userDataAccess);
        return this;
    }

    public AppBuilder addSearchUsersUseCase(SearchUsersDataAccessInterface userDataAccess) {
        searchUsersInteractor = new SearchUsersInteractor(userDataAccess);
        return this;
    }

    public AppBuilder addAddFriendUseCase(AddFriendDataAccessInterface userDataAccess) {
        addFriendInteractor = new AddFriendInteractor(userDataAccess);
        return this;
    }

    public AppBuilder addListFriendsUseCase(ListFriendsDataAccessInterface userDataAccess) {
        listFriendsInteractor = new ListFriendsInteractor(userDataAccess);
        return this;
    }

    public AppBuilder addViewStatsUseCase(ViewStatsDataAccessInterface dataAccess) {
        viewStatsInteractor = new ViewStatsInteractor(dataAccess);
        return this;
    }

    // Starts on the login screen. Without the sign-up/log-in use cases
    // (e.g. testing the map with no database), it goes straight to the map.
    public JFrame build() {
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        if (signupInteractor == null || loginInteractor == null) {
            show(mapView);
        }
        else {
            showLogin();
        }
        return application;
    }

    // Sign up / log in. Getting in goes to the landing page.
    private void showLogin() {
        application.setTitle(APP_NAME);
        show(new LoginView(signupInteractor, loginInteractor, this::showLanding));
    }

    // The landing page for a logged-in user.
    private void showLanding(User user) {
        application.setTitle(APP_NAME + " - " + user.username());
        show(new LandingView(user,
                () -> showMap(user),
                () -> showStats(user),
                () -> showFriends(user),
                this::showLogin));
    }

    // The route-planning map.
    private void showMap(User user) {
        show(withBackButton(mapView, user));
    }

    // Your stats and your friends' progress. Built fresh each time, so the numbers are always current.
    private void showStats(User user) {
        show(withBackButton(new StatsView(user, viewStatsInteractor), user));
    }

    // Search for people and add them as friends.
    private void showFriends(User user) {
        show(withBackButton(
                new FriendsView(user, searchUsersInteractor, addFriendInteractor, listFriendsInteractor), user));
    }

    // Puts a Back button (to the landing page) above a screen.
    private JPanel withBackButton(JPanel content, User user) {
        final JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> showLanding(user));
        final JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(backButton);

        final JPanel screen = new JPanel(new BorderLayout());
        screen.add(topBar, BorderLayout.NORTH);
        screen.add(content, BorderLayout.CENTER);
        return screen;
    }

    // Replaces whatever is in the window with the given screen.
    private void show(JPanel screen) {
        application.setContentPane(screen);
        application.pack();
        application.setLocationRelativeTo(null);
    }
}
