package app;

import data_access.AreaCountryMappingGateway;
import data_access.CachingPlacesGateway;
import data_access.CountryMapping;
import data_access.FileCountryListDataAccessObject;
import data_access.FileCountryRegionDataAccessObject;
import data_access.FilePassportDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.FileWorldMapPassportReader;
import data_access.IpLocationGateway;
import data_access.NominatimGeocodingGateway;
import data_access.OverpassPlacesGateway;
import data_access.PngStatsExporter;
import data_access.TheMealDbClient;
import data_access.WorldmapAccessObject;
import entities.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.account_settings.AccountSettingsViewModel;
import interface_adapter.account_settings.ChangePasswordController;
import interface_adapter.account_settings.ChangePasswordPresenter;
import interface_adapter.account_settings.ChangeUsernameController;
import interface_adapter.account_settings.ChangeUsernamePresenter;
import interface_adapter.account_settings.DeleteAccountController;
import interface_adapter.account_settings.DeleteAccountPresenter;
import interface_adapter.add_stamp.AddStampViewModel;
import interface_adapter.add_stamp.OpenAddStampController;
import interface_adapter.add_stamp.OpenAddStampPresenter;
import interface_adapter.add_stamp.SearchDishController;
import interface_adapter.add_stamp.SearchDishPresenter;
import interface_adapter.add_stamp.StampDishController;
import interface_adapter.add_stamp.StampDishPresenter;
import interface_adapter.bucket_list.BucketListController;
import interface_adapter.bucket_list.BucketListPresenter;
import interface_adapter.bucket_list.BucketListViewModel;
import interface_adapter.discover_dishes.DiscoverDishesController;
import interface_adapter.discover_dishes.DiscoverDishesPresenter;
import interface_adapter.discover_dishes.DiscoverDishesViewModel;
import interface_adapter.discover_dishes.OpenDiscoverDishesPresenter;
import interface_adapter.find_restaurants.FindRestaurantsController;
import interface_adapter.find_restaurants.FindRestaurantsPresenter;
import interface_adapter.find_restaurants.FindRestaurantsViewModel;
import interface_adapter.home.HomeViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.profile.DeleteStampController;
import interface_adapter.profile.DeleteStampPresenter;
import interface_adapter.profile.ExportStatsController;
import interface_adapter.profile.ExportStatsPresenter;
import interface_adapter.profile.OpenProfileController;
import interface_adapter.profile.ProfilePresenter;
import interface_adapter.profile.ProfileViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.world_map.OpenWorldMapController;
import interface_adapter.world_map.OpenWorldMapPresenter;
import interface_adapter.world_map.WorldMapViewModel;
import java.awt.CardLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.bucket_list.BucketListInteractor;
import use_case.change_password.ChangePasswordInputBoundary;
import use_case.change_password.ChangePasswordInteractor;
import use_case.change_password.ChangePasswordOutputBoundary;
import use_case.change_username.ChangeUsernameInputBoundary;
import use_case.change_username.ChangeUsernameInteractor;
import use_case.change_username.ChangeUsernameOutputBoundary;
import use_case.delete_account.DeleteAccountInputBoundary;
import use_case.delete_account.DeleteAccountInteractor;
import use_case.delete_account.DeleteAccountOutputBoundary;
import use_case.delete_stamp.DeleteStampInputBoundary;
import use_case.delete_stamp.DeleteStampInteractor;
import use_case.delete_stamp.DeleteStampOutputBoundary;
import use_case.discover_dishes.ApiAccessBoundary;
import use_case.discover_dishes.DiscoverDishesInputBoundary;
import use_case.discover_dishes.DiscoverDishesInteractor;
import use_case.discover_dishes.DiscoverDishesOutputBoundary;
import use_case.export_stats.ExportStatsInputBoundary;
import use_case.export_stats.ExportStatsInteractor;
import use_case.export_stats.ExportStatsOutputBoundary;
import use_case.find_restaurants.FindRestaurantsInteractor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.logout.LogoutInputBoundary;
import use_case.logout.LogoutInteractor;
import use_case.logout.LogoutOutputBoundary;
import use_case.open_add_stamp.OpenAddStampInteractor;
import use_case.open_discover_dishes.OpenDiscoverDishesInputBoundary;
import use_case.open_discover_dishes.OpenDiscoverDishesInteractor;
import use_case.open_profile.OpenProfileInputBoundary;
import use_case.open_profile.OpenProfileInteractor;
import use_case.open_profile.OpenProfileOutputBoundary;
import use_case.open_world_map.OpenWorldMapInteractor;
import use_case.open_world_map.WorldMapPassportDataAccessInterface;
import use_case.search_dish.SearchDishInteractor;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import use_case.stamp_dish.CountryListDataAccessInterface;
import use_case.stamp_dish.StampDishDataAccessInterface;
import use_case.stamp_dish.StampDishInteractor;
import view.AccountSettingsView;
import view.AddStampView;
import view.DiscoverDishesView;
import view.FindRestaurantsView;
import view.HomeView;
import view.LoginView;
import view.ProfileView;
import view.SignupView;
import view.ViewManager;
import view.WorldMapView;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: uses entities.UserFactory; LoggedIn view replaced by ProfileView;
 * users saved to data/users.json; stamps saved to data/passports;
 * Account Settings screen with change username, change password, and delete account;
 * opens on the Log In screen; margin around every screen;
 * Home screen after log in; Profile shows passport stats with Export.
 */

/** Builds the application by creating each view and wiring up its use cases. */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final UserFactory userFactory = new UserFactory();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);

    // DAO version using local file storage
    final FileUserDataAccessObject userDataAccessObject =
            new FileUserDataAccessObject("data/users.json", userFactory);
    // DAO for passports, one JSON file per user
    final FilePassportDataAccessObject passportDataAccessObject =
            new FilePassportDataAccessObject("data/passports");

    private SignupView signupView;
    private SignupViewModel signupViewModel;
    private LoginViewModel loginViewModel;
    private HomeViewModel homeViewModel;
    private HomeView homeView;
    private final WorldMapViewModel worldMapViewModel = new WorldMapViewModel();
    private WorldMapView worldMapView;
    private ProfileViewModel profileViewModel;
    private ProfileView profileView;
    private AccountSettingsViewModel accountSettingsViewModel;
    private AccountSettingsView accountSettingsView;
    private LoginView loginView;

    private final CountryMapping countryMapping = new CountryMapping();
    private final ApiAccessBoundary mealDbClient = new TheMealDbClient(countryMapping);
    private final AddStampViewModel addStampViewModel = new AddStampViewModel();
    private DiscoverDishesViewModel discoverDishesViewModel;
    private DiscoverDishesView discoverDishesView;
    private FindRestaurantsViewModel findRestaurantsViewModel;
    private FindRestaurantsView findRestaurantsView;

    /** Creates the builder with an empty card panel that will hold every screen. */
    public AppBuilder() {
        cardPanel.setLayout(cardLayout);
        cardPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
    }

    /**
     * Adds the Sign Up screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addSignupView() {
        signupViewModel = new SignupViewModel();
        signupView = new SignupView(signupViewModel);
        cardPanel.add(signupView, SignupViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Log In screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addLoginView() {
        loginViewModel = new LoginViewModel();
        loginView = new LoginView(loginViewModel);
        cardPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Home screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addHomeView() {
        homeViewModel = new HomeViewModel();
        homeView = new HomeView(homeViewModel);

        cardPanel.add(homeView, HomeViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the World Map screen and wires Home's World Map button to the Open World Map use case.
     * Call this before addDiscoverDishesUseCase so the map gets its Discover Dishes button.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addWorldMapView() { // this method should come first when building in main
        worldMapView =
                new WorldMapView(
                        new WorldmapAccessObject().getCountryGraph("/worldmap.geojson"),
                        worldMapViewModel,
                        () -> switchTo(HomeViewModel.VIEW_NAME));
        cardPanel.add(worldMapView, WorldMapView.VIEW_NAME);
        final OpenWorldMapPresenter presenter =
                new OpenWorldMapPresenter(worldMapViewModel, viewManagerModel);
        final WorldMapPassportDataAccessInterface passports =
                new FileWorldMapPassportReader(userDataAccessObject, passportDataAccessObject);
        final OpenWorldMapController controller =
                new OpenWorldMapController(new OpenWorldMapInteractor(passports, presenter));
        homeView.setOnWorldMap(controller::execute);
        return this;
    }

    /**
     * Adds the Profile screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addProfileView() {
        profileViewModel = new ProfileViewModel();
        profileView = new ProfileView(profileViewModel);
        profileView.setOnBack(() -> switchTo(HomeViewModel.VIEW_NAME));
        profileView.setOnAccountSettings(() -> switchTo(AccountSettingsViewModel.VIEW_NAME));
        cardPanel.add(profileView, ProfileViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Account Settings screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addAccountSettingsView() {
        accountSettingsViewModel = new AccountSettingsViewModel();
        accountSettingsView = new AccountSettingsView(accountSettingsViewModel);
        accountSettingsView.setOnBack(() -> switchTo(ProfileViewModel.VIEW_NAME));
        cardPanel.add(accountSettingsView, AccountSettingsViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Adds the Add Stamp screen and wires its search, stamp and open use cases.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addStampView() {
        final CountryListDataAccessInterface countries =
                new FileCountryListDataAccessObject(countryMapping);
        final AddStampView view =
                createStampView(
                        addStampViewModel, mealDbClient, countries, passportDataAccessObject);
        view.addBackToHomeButton(() -> switchTo(HomeViewModel.VIEW_NAME));
        cardPanel.add(view, AddStampViewModel.VIEW_NAME);
        final OpenAddStampInteractor openAddStampInteractor =
                new OpenAddStampInteractor(
                        userDataAccessObject,
                        passportDataAccessObject,
                        countries,
                        new OpenAddStampPresenter(addStampViewModel, viewManagerModel));
        final OpenAddStampController openAddStampController =
                new OpenAddStampController(openAddStampInteractor);
        homeView.setOnAddStamp(openAddStampController::execute);
        return this;
    }

    static AddStampView createStampView(
            AddStampViewModel model,
            ApiAccessBoundary api,
            CountryListDataAccessInterface countries,
            StampDishDataAccessInterface passports) {
        final SearchDishInteractor search =
                new SearchDishInteractor(api, countries, new SearchDishPresenter(model));
        final StampDishInteractor stamp =
                new StampDishInteractor(passports, countries, new StampDishPresenter(model));
        return new AddStampView(
                model, new SearchDishController(search), new StampDishController(stamp));
    }

    /** Shows the screen with the given view name. */
    private void switchTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }

    /**
     * Wires the Sign Up use case to the Sign Up screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addSignupUseCase() {
        final SignupOutputBoundary signupOutputBoundary =
                new SignupPresenter(viewManagerModel, signupViewModel, loginViewModel);
        final SignupInputBoundary userSignupInteractor =
                new SignupInteractor(userDataAccessObject, signupOutputBoundary, userFactory);

        final SignupController controller = new SignupController(userSignupInteractor);
        signupView.setSignupController(controller);
        return this;
    }

    /**
     * Wires the Log In use case to the Log In screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addLoginUseCase() {
        final LoginOutputBoundary loginOutputBoundary =
                new LoginPresenter(
                        viewManagerModel,
                        homeViewModel,
                        profileViewModel,
                        accountSettingsViewModel,
                        loginViewModel);
        final LoginInputBoundary loginInteractor =
                new LoginInteractor(userDataAccessObject, loginOutputBoundary);

        final LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    /**
     * Adds the Logout Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addLogoutUseCase() {
        final LogoutOutputBoundary logoutOutputBoundary =
                new LogoutPresenter(
                        viewManagerModel,
                        homeViewModel,
                        profileViewModel,
                        accountSettingsViewModel,
                        loginViewModel,
                        findRestaurantsViewModel);

        final LogoutInputBoundary logoutInteractor =
                new LogoutInteractor(userDataAccessObject, logoutOutputBoundary);

        final LogoutController logoutController = new LogoutController(logoutInteractor);
        homeView.setLogoutController(logoutController);
        return this;
    }

    /**
     * Adds the Change Password Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addChangePasswordUseCase() {
        final ChangePasswordOutputBoundary changePasswordOutputBoundary =
                new ChangePasswordPresenter(viewManagerModel, accountSettingsViewModel);
        final ChangePasswordInputBoundary changePasswordInteractor =
                new ChangePasswordInteractor(userDataAccessObject, changePasswordOutputBoundary);

        final ChangePasswordController changePasswordController =
                new ChangePasswordController(changePasswordInteractor);
        accountSettingsView.setChangePasswordController(changePasswordController);
        return this;
    }

    /**
     * Adds the Delete Account Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addDeleteAccountUseCase() {
        final DeleteAccountOutputBoundary deleteAccountOutputBoundary =
                new DeleteAccountPresenter(
                        viewManagerModel,
                        homeViewModel,
                        profileViewModel,
                        accountSettingsViewModel,
                        loginViewModel);
        final DeleteAccountInputBoundary deleteAccountInteractor =
                new DeleteAccountInteractor(
                        userDataAccessObject,
                        passportDataAccessObject,
                        deleteAccountOutputBoundary);

        final DeleteAccountController deleteAccountController =
                new DeleteAccountController(deleteAccountInteractor);
        accountSettingsView.setDeleteAccountController(deleteAccountController);
        return this;
    }

    /**
     * Adds the Change Username Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addChangeUsernameUseCase() {
        final ChangeUsernameOutputBoundary changeUsernameOutputBoundary =
                new ChangeUsernamePresenter(
                        viewManagerModel,
                        homeViewModel,
                        profileViewModel,
                        accountSettingsViewModel);
        final ChangeUsernameInputBoundary changeUsernameInteractor =
                new ChangeUsernameInteractor(userDataAccessObject, changeUsernameOutputBoundary);

        final ChangeUsernameController changeUsernameController =
                new ChangeUsernameController(changeUsernameInteractor);
        accountSettingsView.setChangeUsernameController(changeUsernameController);
        return this;
    }

    /**
     * Adds the Open Profile Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addOpenProfileUseCase() {
        final OpenProfileOutputBoundary openProfileOutputBoundary =
                new ProfilePresenter(viewManagerModel, profileViewModel);
        final OpenProfileInputBoundary openProfileInteractor =
                new OpenProfileInteractor(
                        userDataAccessObject,
                        passportDataAccessObject,
                        new FileCountryRegionDataAccessObject(countryMapping),
                        openProfileOutputBoundary);

        final OpenProfileController openProfileController =
                new OpenProfileController(openProfileInteractor);
        homeView.setOpenProfileController(openProfileController);
        profileView.setOpenProfileController(openProfileController);
        return this;
    }

    /**
     * Adds the Delete Stamp Use Case to the application (the Delete stamp button on the Profile).
     *
     * @return this builder
     */
    public AppBuilder addDeleteStampUseCase() {
        final DeleteStampOutputBoundary deleteStampOutputBoundary =
                new DeleteStampPresenter(profileViewModel);
        final DeleteStampInputBoundary deleteStampInteractor =
                new DeleteStampInteractor(
                        userDataAccessObject, passportDataAccessObject, deleteStampOutputBoundary);
        profileView.setDeleteStampController(new DeleteStampController(deleteStampInteractor));
        return this;
    }

    /**
     * Adds the Export Stats Use Case to the application.
     *
     * @return this builder
     */
    public AppBuilder addExportStatsUseCase() {
        final ExportStatsOutputBoundary exportStatsOutputBoundary =
                new ExportStatsPresenter(profileViewModel);
        final ExportStatsInputBoundary exportStatsInteractor =
                new ExportStatsInteractor(
                        userDataAccessObject,
                        passportDataAccessObject,
                        new FileCountryRegionDataAccessObject(countryMapping),
                        new PngStatsExporter(),
                        exportStatsOutputBoundary);

        final ExportStatsController exportStatsController =
                new ExportStatsController(exportStatsInteractor);
        profileView.setExportStatsController(exportStatsController);
        return this;
    }

    /**
     * Registers the discover dishes screen with the application.
     *
     * @return this builder for further configuration
     */
    public AppBuilder addDiscoverDishesView() {
        discoverDishesViewModel = new DiscoverDishesViewModel();
        BucketListViewModel bucketModel = new BucketListViewModel();
        BucketListController bucketList =
                new BucketListController(
                        new BucketListInteractor(
                                passportDataAccessObject, new BucketListPresenter(bucketModel)));
        discoverDishesView =
                new DiscoverDishesView(
                        discoverDishesViewModel,
                        countryMapping.getCountryNamesByCode(),
                        bucketList,
                        bucketModel);
        discoverDishesView.addBackToProfileButton(() -> switchTo(HomeViewModel.VIEW_NAME));
        discoverDishesView.setOnFindRestaurants(
                countryCode -> {
                    findRestaurantsViewModel.showFrom(true, countryCode);
                    switchTo(FindRestaurantsViewModel.VIEW_NAME);
                });
        cardPanel.add(discoverDishesView, DiscoverDishesViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Connects the discover dishes controls to their use case.
     *
     * @return this builder for further configuration
     */
    public AppBuilder addDiscoverDishesUseCase() {
        final OpenDiscoverDishesInputBoundary openDiscover =
                new OpenDiscoverDishesInteractor(
                        userDataAccessObject,
                        new OpenDiscoverDishesPresenter(discoverDishesViewModel, viewManagerModel));
        final Consumer<String> openForCountry =
                countryCode -> {
                    discoverDishesView.resetSearch(countryCode);
                    openDiscover.execute();
                };
        homeView.setOnDiscover(() -> openForCountry.accept(null));
        if (worldMapView != null) {
            worldMapView.addDiscoverDishesButton(openForCountry);
        }
        final DiscoverDishesOutputBoundary presenter =
                new DiscoverDishesPresenter(discoverDishesViewModel);
        final DiscoverDishesInputBoundary interactor =
                new DiscoverDishesInteractor(mealDbClient, presenter);
        final DiscoverDishesController controller = new DiscoverDishesController(interactor);
        discoverDishesView.setDiscoverDishesController(controller);
        return this;
    }

    /**
     * Adds the Find Restaurants Nearby screen.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addFindRestaurantsView() {
        findRestaurantsViewModel = new FindRestaurantsViewModel();
        findRestaurantsView =
                new FindRestaurantsView(
                        findRestaurantsViewModel, countryMapping.getCountryNamesByCode());
        findRestaurantsView.setOnBack(() -> switchTo(HomeViewModel.VIEW_NAME));
        findRestaurantsView.setOnBackToDiscover(() -> switchTo(DiscoverDishesViewModel.VIEW_NAME));
        cardPanel.add(findRestaurantsView, FindRestaurantsViewModel.VIEW_NAME);
        return this;
    }

    /**
     * Wires the Find Restaurants use case to its screen, using Nominatim, IP location and a cached
     * Overpass gateway.
     *
     * @return this builder, for chaining
     */
    public AppBuilder addFindRestaurantsUseCase() {
        final FindRestaurantsPresenter presenter =
                new FindRestaurantsPresenter(findRestaurantsViewModel);
        final FindRestaurantsInteractor interactor =
                new FindRestaurantsInteractor(
                        new AreaCountryMappingGateway(countryMapping),
                        new NominatimGeocodingGateway(),
                        new IpLocationGateway(),
                        new CachingPlacesGateway(new OverpassPlacesGateway()),
                        presenter);
        final FindRestaurantsController controller = new FindRestaurantsController(interactor);
        findRestaurantsView.setFindRestaurantsController(controller);
        return this;
    }

    /**
     * Creates the app window and opens it on the Log In screen.
     *
     * @return the app window, ready to be shown
     */
    public JFrame build() {
        final JFrame application = new JFrame("Food Passport");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(cardPanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}
