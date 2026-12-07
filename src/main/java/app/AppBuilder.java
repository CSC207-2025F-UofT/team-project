package app;

import data_access.BRouterRoutingDataAccessObject;
import data_access.NominatimPlaceNameDataAccessObject;
import entity.Route;
import entity.User;
import interface_adapter.recommendations.RecommendationsController;
import interface_adapter.recommendations.RecommendationsPresenter;
import interface_adapter.recommendations.RecommendationsViewModel;
import interface_adapter.route_planner.AddWaypointController;
import interface_adapter.route_planner.FindPathController;
import interface_adapter.route_planner.LookUpPlaceNameController;
import interface_adapter.route_planner.MoveWaypointController;
import interface_adapter.route_planner.RoutePathPresenter;
import interface_adapter.route_planner.RoutePlannerPresenter;
import interface_adapter.route_planner.RoutePlannerViewModel;
import interface_adapter.route_planner.SaveRouteController;
import interface_adapter.route_planner.SaveRoutePresenter;
import use_case.add_friend.AddFriendDataAccessInterface;
import use_case.add_friend.AddFriendInteractor;
import use_case.add_waypoint.AddWaypointInputBoundary;
import use_case.add_waypoint.AddWaypointInteractor;
import use_case.find_path.FindPathInputBoundary;
import use_case.find_path.FindPathInteractor;
import use_case.list_friends.ListFriendsDataAccessInterface;
import use_case.list_friends.ListFriendsInteractor;
import use_case.login.LoginInteractor;
import use_case.login.LoginUserDataAccessInterface;
import use_case.look_up_place_name.LookUpPlaceNameInputBoundary;
import use_case.look_up_place_name.LookUpPlaceNameInteractor;
import use_case.move_waypoint.MoveWaypointInputBoundary;
import use_case.move_waypoint.MoveWaypointInteractor;
import use_case.recommend_routes.RecommendRoutesInputBoundary;
import use_case.recommend_routes.RecommendRoutesInteractor;
import use_case.recommendation.FrechetRouteSimilarity;
import use_case.recommendation.RecommendationDataAccessInterface;
import use_case.recommendation.RecommendationInteractor;
import use_case.save_route.SaveRouteDataAccessInterface;
import use_case.save_route.SaveRouteInputBoundary;
import use_case.save_route.SaveRouteInteractor;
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
import views.RecommendationsView;
import views.StatsView;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

// Builds the application and switches between its screens:
// Login -> Landing -> Map / Routes (yours, recommended, similar hikers') / Stats / Friends (each with a Back button).
public class AppBuilder {

    private static final String APP_NAME = "HikeID - Walking Route Planner";

    private final JFrame application = new JFrame(APP_NAME);
    private final Route plannedRoute = new Route("Untitled route");
    private RoutePlannerViewModel routePlannerViewModel;
    private MapView mapView;
    private RecommendationsView recommendationsView;
    private SignupInteractor signupInteractor;
    private LoginInteractor loginInteractor;
    private SearchUsersInteractor searchUsersInteractor;
    private AddFriendInteractor addFriendInteractor;
    private ListFriendsInteractor listFriendsInteractor;
    private ViewStatsInteractor viewStatsInteractor;

    public AppBuilder addMapView() {
        routePlannerViewModel = new RoutePlannerViewModel();
        mapView = new MapView(routePlannerViewModel);
        return this;
    }

    public AppBuilder addAddWaypointUseCase() {
        final AddWaypointInputBoundary interactor =
                new AddWaypointInteractor(plannedRoute, new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setAddWaypointController(new AddWaypointController(interactor));
        return this;
    }

    public AppBuilder addMoveWaypointUseCase() {
        final MoveWaypointInputBoundary interactor =
                new MoveWaypointInteractor(plannedRoute, new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setMoveWaypointController(new MoveWaypointController(interactor));
        return this;
    }

    public AppBuilder addFindPathUseCase() {
        final FindPathInputBoundary interactor = new FindPathInteractor(plannedRoute,
                new BRouterRoutingDataAccessObject(), new RoutePathPresenter(routePlannerViewModel));
        mapView.setFindPathController(new FindPathController(interactor));
        return this;
    }

    public AppBuilder addLookUpPlaceNameUseCase() {
        final LookUpPlaceNameInputBoundary interactor = new LookUpPlaceNameInteractor(
                new NominatimPlaceNameDataAccessObject(), new RoutePlannerPresenter(routePlannerViewModel));
        mapView.setLookUpPlaceNameController(new LookUpPlaceNameController(interactor));
        return this;
    }

    public AppBuilder addSaveRouteUseCase(SaveRouteDataAccessInterface routeDataAccess) {
        final SaveRouteInputBoundary interactor = new SaveRouteInteractor(plannedRoute, routeDataAccess,
                new SaveRoutePresenter(routePlannerViewModel));
        mapView.setSaveRouteController(new SaveRouteController(interactor));
        return this;
    }

    // The recommendations screen, using the similarity algorithms from the recommendation use case.
    public AppBuilder addRecommendationsUseCase(RecommendationDataAccessInterface dataAccess) {
        final RecommendationsViewModel viewModel = new RecommendationsViewModel();
        final RecommendRoutesInputBoundary interactor = new RecommendRoutesInteractor(
                new RecommendationInteractor(dataAccess, new FrechetRouteSimilarity()), dataAccess,
                new RecommendationsPresenter(viewModel));
        recommendationsView = new RecommendationsView(viewModel, new RecommendationsController(interactor));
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

    // The landing page for a logged-in user, who from now on owns the routes saved on the map.
    private void showLanding(User user) {
        routePlannerViewModel.getState().setUsername(user.username());
        application.setTitle(APP_NAME + " - " + user.username());
        show(new LandingView(user,
                () -> showMap(user),
                () -> showRecommendations(user),
                () -> showStats(user),
                () -> showFriends(user),
                this::showLogin));
    }

    // The route-planning map.
    private void showMap(User user) {
        show(withBackButton(mapView, user));
    }

    // The user's routes, recommended routes and similar hikers' routes, drawn on the map.
    // Reloaded each time, so newly saved routes show up.
    private void showRecommendations(User user) {
        show(withBackButton(recommendationsView, user));
        recommendationsView.loadFor(user.username());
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
