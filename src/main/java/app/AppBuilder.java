package app;

import api.HorizonsCall;
import api.HorizonsSearchGateway;
import data_access.FilePostDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.HorizonsEphemerisDataAccessObject;
import entity.UserFactory;
import interface_adapter.DialogActivationController;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewSwitchController;
import interface_adapter.explore.ExploreController;
import interface_adapter.explore.ExplorePresenter;
import interface_adapter.explore.ExploreViewModel;
import interface_adapter.get_ephemeris.GetEphemerisController;
import interface_adapter.get_ephemeris.GetEphemerisPresenter;
import interface_adapter.get_ephemeris.GetEphemerisViewModel;
import interface_adapter.body_code_search.SearchViewModel;
import interface_adapter.body_code_search.SearchController;
import interface_adapter.body_code_search.SearchPresenter;
import interface_adapter.body_code_search.BodySelectionController;
import interface_adapter.body_code_search.SearchModeController;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.saved_queries.SavedQueriesController;
import interface_adapter.saved_queries.SavedQueriesPresenter;
import interface_adapter.saved_queries.SavedQueriesViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.upload.UploadController;
import interface_adapter.upload.UploadPresenter;
import interface_adapter.upload.UploadViewModel;
import use_case.get_ephemeris.CelestialPositionDataAccessInterface;
import use_case.get_ephemeris.GetEphemerisInputBoundary;
import use_case.get_ephemeris.GetEphemerisInteractor;
import use_case.get_ephemeris.GetEphemerisOutputBoundary;
import use_case.explore.ExploreInputBoundary;
import use_case.explore.ExploreInteractor;
import use_case.explore.ExploreOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.saved_queries.SavedQueriesInputBoundary;
import use_case.saved_queries.SavedQueriesInteractor;
import use_case.saved_queries.SavedQueriesOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.upload.UploadInputBoundary;
import use_case.upload.UploadInteractor;
import use_case.upload.UploadOutputBoundary;
import use_case.body_code_search.SearchInteractor;
import view.ExploreView;
import view.LoginView;
import view.MainView;
import view.SavedQueriesView;
import view.SignupView;
import view.UploadView;
import view.UserView;
import view.ViewManager;
import view.search_dialog.MajorBodySearchView;
import view.search_dialog.SearchView;
import view.search_dialog.SmallBodySearchView;

import interface_adapter.saved_queries.SavedQueriesController;
import interface_adapter.saved_queries.SavedQueriesPresenter;
import interface_adapter.saved_queries.SavedQueriesViewModel;
import use_case.saved_queries.SavedQueriesInputBoundary;
import use_case.saved_queries.SavedQueriesOutputBoundary;
import use_case.saved_queries.SavedQueriesInteractor;
import view.SavedQueriesView;

import javax.swing.*;
import java.awt.*;

/**
 * Builds the application by creating and wiring together all views and use cases.
 */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final UserFactory userFactory = new UserFactory();
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    private final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("users.csv", userFactory);
    private final FilePostDataAccessObject postDataAccessObject =
            new FilePostDataAccessObject("uploads", "/explore/mock_posts.csv");

    private LoginViewModel loginViewModel;
    private LoginView loginView;
    private LoggedInViewModel loggedInViewModel;
    private MainView mainView;
    private SearchViewModel searchViewModel;
    private SearchView searchView;
    private MajorBodySearchView majorBodySearchView;
    private SmallBodySearchView smallBodySearchView;
    private UserView userView;
    private SignupViewModel signupViewModel;
    private SignupView signupView;
    private UploadViewModel uploadViewModel;
    private UploadView uploadView;
    private ExploreViewModel exploreViewModel;
    private ExploreView exploreView;
    private SavedQueriesViewModel savedQueriesViewModel;
    private SavedQueriesView savedQueriesView;
    private GetEphemerisViewModel getEphemerisViewModel;

    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
    }

    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(centered(loginView), LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(centered(signupView), SignupViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addMainView() {
        loggedInViewModel = new LoggedInViewModel();
        getEphemerisViewModel = new GetEphemerisViewModel();

        mainView = new MainView(loggedInViewModel, getEphemerisViewModel);

        cardPanel.add(mainView, LoggedInViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the user view. Must be called after addMainView(), since both share the LoggedInViewModel.
     * @return this builder
     */
    public AppBuilder addUserView() {
        userView = new UserView(loggedInViewModel);
        cardPanel.add(centered(userView), LoggedInViewModel.USER_VIEW_NAME);
        return this;
    }

    /**
     * Adds the upload view. Must be called after addMainView(), since it reads the logged-in username.
     * @return This builder.
     */
    public AppBuilder addUploadView() {
        uploadViewModel = new UploadViewModel();
        uploadView = new UploadView(uploadViewModel, loggedInViewModel);
        cardPanel.add(centered(uploadView), UploadViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the explore view.
     * @return This builder.
     */
    public AppBuilder addExploreView() {
        exploreViewModel = new ExploreViewModel();
        exploreView = new ExploreView(exploreViewModel);
        // The explore view fills the whole window, so it is not centered.
        cardPanel.add(exploreView, ExploreViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the saved queries view. Must be called after addMainView().
     * @return this builder
     */
    public AppBuilder addSavedQueriesView() {
        savedQueriesViewModel = new SavedQueriesViewModel();
        savedQueriesView = new SavedQueriesView(savedQueriesViewModel);
        cardPanel.add(savedQueriesView, SavedQueriesViewModel.VIEW_NAME);
        // Clears the displayed observations when the logged-in state changes.
        loggedInViewModel.addListener(savedQueriesViewModel::clear);
        return this;
    }

    /**
     * Connects the navigation buttons (e.g. Sign up, User, Back) to the view manager.
     * @return this builder
     */
    public AppBuilder addNavigation() {
        final ViewSwitchController viewSwitchController = new ViewSwitchController(viewManagerModel);
        loginView.setViewSwitchController(viewSwitchController);
        mainView.setViewSwitchController(viewSwitchController);
        userView.setViewSwitchController(viewSwitchController);
        uploadView.setViewSwitchController(viewSwitchController);
        exploreView.setViewSwitchController(viewSwitchController);
        savedQueriesView.setViewSwitchController(viewSwitchController);
        return this;
    }

    public AppBuilder addDialog() {
        final DialogActivationController dialogActivationController = new DialogActivationController(searchViewModel);
        mainView.setDialogActivationController(dialogActivationController);
        searchView.setDialogActivationController(dialogActivationController);
        return this;
    }

    public AppBuilder addSearchDialog() {
        searchViewModel = new SearchViewModel();
        SearchModeController searchModeController = new SearchModeController(searchViewModel);
        searchView = new SearchView(searchViewModel, searchModeController, majorBodySearchView, smallBodySearchView);
        return this;
    }

    public AppBuilder addSearchUseCase() {
        SearchPresenter searchPresenter = new SearchPresenter(searchViewModel);
        SearchController searchController = new SearchController(
            new SearchInteractor(new HorizonsSearchGateway(new HorizonsCall()), searchPresenter));
        smallBodySearchView.setSearchController(searchController);
        majorBodySearchView.setSearchController(searchController);
        searchView.setBodySelectionController(new BodySelectionController(loggedInViewModel));
        return this;
    }

    public AppBuilder addMajorBodySearchView() {
        majorBodySearchView = new MajorBodySearchView();
        return this;
    }

    public AppBuilder addSmallBodySearchView() {
        smallBodySearchView = new SmallBodySearchView();
        return this;
    }

    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
        final LoginInputBoundary loginInteractor =
                new LoginInteractor(userDataAccessObject, loginOutputBoundary);

        final LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary signupInteractor =
                new SignupInteractor(userDataAccessObject, signupOutputBoundary, userFactory);

        final SignupController signupController = new SignupController(signupInteractor);
        signupView.setSignupController(signupController);
        return this;
    }

    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary =
                new LogoutPresenter(viewManagerModel, loggedInViewModel, loginViewModel);
        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        userView.setLogoutController(logoutController);
        return this;
    }

    /**
     * Adds the Upload Use Case. Must be called after addUploadView().
     * @return This builder.
     */
    public AppBuilder addUploadUseCase() {
        final UploadOutputBoundary uploadOutputBoundary = new UploadPresenter(uploadViewModel);
        final UploadInputBoundary uploadInteractor =
                new UploadInteractor(postDataAccessObject, uploadOutputBoundary);

        final UploadController uploadController = new UploadController(uploadInteractor);
        uploadView.setUploadController(uploadController);
        return this;
    }

    /**
     * Adds the Explore Use Case. Must be called after addMainView() and addExploreView().
     * @return This builder.
     */
    public AppBuilder addExploreUseCase() {
        final ExploreOutputBoundary exploreOutputBoundary =
                new ExplorePresenter(viewManagerModel, exploreViewModel);
        final ExploreInputBoundary exploreInteractor =
                new ExploreInteractor(postDataAccessObject, exploreOutputBoundary);

        final ExploreController exploreController = new ExploreController(exploreInteractor);
        mainView.setExploreController(exploreController);
        return this;
    }

    /**
     * Adds the saved queries use case to the application.
     * Connects the presenter, interactor and controller to the views.
     * Must be called after addUserView() and addSavedQueriesView().
     * @return this builder
     */
    public AppBuilder addSavedQueriesUseCase() {
        final SavedQueriesOutputBoundary savedQueriesOutputBoundary =
                new SavedQueriesPresenter(
                        savedQueriesViewModel, viewManagerModel);

        final SavedQueriesInputBoundary savedQueriesInteractor =
                new SavedQueriesInteractor(
                        userDataAccessObject, savedQueriesOutputBoundary);

        final SavedQueriesController savedQueriesController =
                new SavedQueriesController(savedQueriesInteractor);

        savedQueriesView.setSavedQueriesController(savedQueriesController);
        userView.setSavedQueriesController(savedQueriesController);

        return this;
    }

    /**
     * Adds the Get Ephemeris use case. Must be called after addGetEphemerisView().
     * @return this builder
     */
    public AppBuilder addGetEphemerisUseCase() {
        final HorizonsCall horizonsCall = new HorizonsCall();
        final CelestialPositionDataAccessInterface dataAccess = new HorizonsEphemerisDataAccessObject(horizonsCall);
        final GetEphemerisOutputBoundary outputBoundary = new GetEphemerisPresenter(getEphemerisViewModel);
        final GetEphemerisInputBoundary interactor = new GetEphemerisInteractor(dataAccess, outputBoundary);
        final GetEphemerisController controller = new GetEphemerisController(interactor);

        mainView.setGetEphemerisController(controller);

        return this;
    }

    /**
     * Wraps a view so it keeps its natural size and stays centered
     * when the window is resized, instead of stretching across the screen.
     */
    private static JPanel centered(JComponent view) {
        final JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.add(view);
        return wrapper;
    }

    public JFrame build() {
        final JFrame application = new JFrame("Azimuth");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.add(cardPanel);

        viewManagerModel.setState(SignupViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
