package app;

import entity.Route;
import entity.User;
import interface_adapter.add_waypoint.AddWaypointController;
import interface_adapter.add_waypoint.AddWaypointPresenter;
import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInteractor;
import use_case.add_waypoint.AddWaypointOutputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupUserDataAccessInterface;
import views.LandingView;
import views.LoginView;
import views.MapView;

import javax.swing.*;
import java.awt.*;

// Builds the application and switches between its screens: Login -> Landing -> Map.
public class AppBuilder {

    private static final String APP_NAME = "StravaClone";

    private final JFrame application = new JFrame(APP_NAME);
    private final Route plannedRoute = new Route("Untitled route");
    private MapView mapView;
    private SignupInteractor signupInteractor;
    private LoginInteractor loginInteractor;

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

    // Screen 1: sign up / log in. Getting in goes to the landing page.
    private void showLogin() {
        application.setTitle(APP_NAME);
        show(new LoginView(signupInteractor, loginInteractor, this::showLanding));
    }

    // Screen 2: the landing page for a logged-in user.
    private void showLanding(User user) {
        application.setTitle(APP_NAME + " - " + user.username());
        show(new LandingView(user, () -> showMap(user), this::showLogin));
    }

    // Screen 3: the route-planning map, with a Back button to the landing page.
    private void showMap(User user) {
        final JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> showLanding(user));
        final JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(backButton);

        final JPanel screen = new JPanel(new BorderLayout());
        screen.add(topBar, BorderLayout.NORTH);
        screen.add(mapView, BorderLayout.CENTER);
        show(screen);
    }

    // Replaces whatever is in the window with the given screen.
    private void show(JPanel screen) {
        application.setContentPane(screen);
        application.pack();
        application.setLocationRelativeTo(null);
    }
}
