package app;

import data_access.FileActivityDataAccessObject;
import data_access.FileJournalDataAccessObject;
import data_access.FilePackingDataAccessObject;
import data_access.FilePhotoStorage;
import data_access.FileTripDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.FrankfurterCurrencyGateway;
import data_access.GeoapifyMapGateway;
import data_access.GooglePlacePhotoService;
import data_access.GooglePlacesDataAccessObject;
import data_access.HtmlJournalExporter;
import data_access.OpenMeteoWeatherGateway;
import data_access.PasswordHasher;
import entity.Trip;
import interface_adapter.activity_recommendation.ActivityRecommendationsViewModel;
import interface_adapter.activity_recommendation.GetRecommendationsController;
import interface_adapter.activity_recommendation.GetRecommendationsPresenter;
import interface_adapter.activity_scheduling.ActivitySchedulingViewModel;
import interface_adapter.activity_scheduling.CreateActivityController;
import interface_adapter.activity_scheduling.CreateActivityPresenter;
import interface_adapter.activity_scheduling.DeleteActivityController;
import interface_adapter.activity_scheduling.DeleteActivityPresenter;
import interface_adapter.activity_scheduling.GetActivitiesController;
import interface_adapter.activity_scheduling.GetActivitiesPresenter;
import interface_adapter.activity_scheduling.UpdateActivityController;
import interface_adapter.activity_scheduling.UpdateActivityPresenter;
import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionPresenter;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;
import interface_adapter.journal.ExportJournalController;
import interface_adapter.journal.ExportJournalPresenter;
import interface_adapter.journal.JournalViewModel;
import interface_adapter.journal.SearchLocationController;
import interface_adapter.journal.SearchLocationPresenter;
import interface_adapter.journal.WriteJournalEntryController;
import interface_adapter.journal.WriteJournalEntryPresenter;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.packing_checklist.CreatePackingItemController;
import interface_adapter.packing_checklist.CreatePackingItemPresenter;
import interface_adapter.packing_checklist.DeletePackingItemController;
import interface_adapter.packing_checklist.DeletePackingItemPresenter;
import interface_adapter.packing_checklist.GetPackingItemsController;
import interface_adapter.packing_checklist.GetPackingItemsPresenter;
import interface_adapter.packing_checklist.PackingChecklistViewModel;
import interface_adapter.packing_checklist.UpdatePackingItemController;
import interface_adapter.packing_checklist.UpdatePackingItemPresenter;
import interface_adapter.packing_progress.TogglePackingStatusController;
import interface_adapter.packing_progress.TogglePackingStatusPresenter;
import interface_adapter.register.RegisterController;
import interface_adapter.register.RegisterPresenter;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;
import interface_adapter.trip_management.CreateTripController;
import interface_adapter.trip_management.CreateTripPresenter;
import interface_adapter.trip_management.CreateTripViewModel;
import interface_adapter.trip_management.DeleteTripController;
import interface_adapter.trip_management.DeleteTripPresenter;
import interface_adapter.trip_management.GetTripsController;
import interface_adapter.trip_management.GetTripsPresenter;
import interface_adapter.trip_management.GetTripsViewModel;
import interface_adapter.trip_management.UpdateTripController;
import interface_adapter.trip_management.UpdateTripPresenter;
import interface_adapter.trip_memories.ViewSavedTripsController;
import interface_adapter.trip_memories.ViewSavedTripsPresenter;
import interface_adapter.trip_memories.ViewSavedTripsViewModel;
import interface_adapter.trip_memories.ViewTripMemoriesController;
import interface_adapter.trip_memories.ViewTripMemoriesPresenter;
import interface_adapter.trip_memories.ViewTripMemoriesViewModel;
import use_case.activity_recommendation.GetRecommendationsInteractor;
import use_case.activity_recommendation.PlacesGateway;
import use_case.activity_scheduling.ActivityGateway;
import use_case.activity_scheduling.CreateActivityInteractor;
import use_case.activity_scheduling.DeleteActivityInteractor;
import use_case.activity_scheduling.GetActivitiesInteractor;
import use_case.activity_scheduling.UpdateActivityInteractor;
import use_case.currency_conversion.CurrencyConversionInteractor;
import use_case.journal.ExportJournalInteractor;
import use_case.journal.SearchLocationInteractor;
import use_case.journal.WriteJournalEntryInteractor;
import use_case.login.LoginInteractor;
import use_case.packing_checklist.CreatePackingItemInteractor;
import use_case.packing_checklist.DeletePackingItemInteractor;
import use_case.packing_checklist.GetPackingItemsInteractor;
import use_case.packing_checklist.PackingGateway;
import use_case.packing_checklist.UpdatePackingItemInteractor;
import use_case.packing_progress.TogglePackingStatusInteractor;
import use_case.register.RegisterInteractor;
import use_case.trip_management.CreateTripInteractor;
import use_case.trip_management.DeleteTripInteractor;
import use_case.trip_management.GetTripsInteractor;
import use_case.trip_management.TripGateway;
import use_case.trip_management.UpdateTripInteractor;
import use_case.trip_memories.ViewSavedTripsInteractor;
import use_case.trip_memories.ViewTripMemoriesInteractor;
import use_case.weather_forecast.WeatherForecastInteractor;
import interface_adapter.weather_forecast.WeatherForecastController;
import interface_adapter.weather_forecast.WeatherForecastPresenter;
import interface_adapter.weather_forecast.WeatherForecastViewModel;
import view.ActivityRecommendationsView;
import view.ActivitySchedulingView;
import view.CreateTripView;
import view.CurrencyConversionView;
import view.DashboardView;
import view.JournalHubView;
import view.JournalView;
import view.LoginView;
import view.MyTripsView;
import view.PackingChecklistView;
import view.RegisterView;
import view.RoamlyStyle;
import view.RoamlyTabbedPane;
import view.SavedTripsView;
import view.TripMemoriesView;
import view.WeatherForecastView;

import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Builds the Roamly application: creates each use case's interactor, presenter, controller
 * and view, and connects the screens to each other.
 *
 * <p>Each {@code add...} method sets up one feature. Call them in the order {@link Main} does,
 * because some features link to screens added earlier (for example, My Trips opens the
 * packing checklist, so the packing checklist is added first).
 *
 * <p>This class is the only place that knows about every layer. The views only see their
 * controllers and view models, and the interactors only see the gateway interfaces.
 */
public class AppBuilder {

    // Names of the screens in the card layout.
    static final String LOGIN = "login";
    static final String REGISTER = "register";
    static final String DASHBOARD = "dashboard";
    static final String CREATE_TRIP = "createTrip";
    static final String MY_TRIPS = "myTrips";
    static final String PACKING = "packingChecklist";
    static final String ACTIVITIES = "activities";
    static final String RECOMMENDATIONS = "recommendations";
    static final String JOURNAL_HUB = "journalHub";
    static final String JOURNAL = "journal";
    static final String TRIP_MEMORIES = "tripMemories";
    static final String CURRENCY = "currency";
    static final String WEATHER = "weather";

    private static final String BACK_TO_HOME = "Back to Home";
    private static final String BACK_TO_MY_TRIPS = "Back to My Trips";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final List<String> screenNames = new ArrayList<>();

    private final SessionManager session = new SessionManager();
    private final Supplier<String> userIdSupplier = session::getUserId;

    // Steps that clear one feature's user-specific state when the user logs out.
    private final List<Runnable> logoutSteps = new ArrayList<>();

    // Storage shared by several features.
    private final Path dataDirectory;
    private final FileUserDataAccessObject userGateway;
    private final TripGateway tripGateway;
    private final PackingGateway packingGateway;
    private final ActivityGateway activityGateway;
    private final FileJournalDataAccessObject journalGateway;

    // Screens that other features link to.
    private LoginViewModel loginViewModel;
    private JTabbedPane tripTabs;
    private MyTripsView myTripsView;
    private GetTripsController getTripsController;
    private GetTripsViewModel getTripsViewModel;
    private CreateTripView createTripView;
    private PackingChecklistView packingChecklistView;
    private ActivitySchedulingView activitySchedulingView;
    private ActivityRecommendationsView recommendationsView;
    private JournalView journalView;
    private JournalHubView journalHubView;
    private SavedTripsView savedTripsView;

    // Whether the open journal was reached from the Journal hub (rather than from My Trips),
    // so its Back button returns to the right place.
    private boolean journalOpenedFromHub;

    public AppBuilder(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.userGateway = new FileUserDataAccessObject(
                dataDirectory.resolve("users.json"));
        this.tripGateway = new FileTripDataAccessObject(
                dataDirectory.resolve("trips.json"));
        this.packingGateway = new FilePackingDataAccessObject(
                dataDirectory.resolve("packing.json"));
        this.activityGateway = new FileActivityDataAccessObject(
                dataDirectory.resolve("activities.json"));
        this.journalGateway = new FileJournalDataAccessObject(
                dataDirectory.resolve("journal.json"));
    }

    // ------------------------------------------------------------------
    // Accounts: register, log in (Andrew)
    // ------------------------------------------------------------------

    public AppBuilder addLoginAndRegister() {
        PasswordHasher passwordHasher = new PasswordHasher();

        loginViewModel = new LoginViewModel();
        LoginController loginController = new LoginController(
                new LoginInteractor(
                        userGateway,
                        new LoginPresenter(loginViewModel),
                        passwordHasher));

        RegisterViewModel registerViewModel = new RegisterViewModel();
        RegisterController registerController = new RegisterController(
                new RegisterInteractor(
                        userGateway,
                        new RegisterPresenter(registerViewModel),
                        passwordHasher));

        LoginView loginView = new LoginView(
                loginController, loginViewModel, () -> show(REGISTER));
        RegisterView registerView = new RegisterView(
                registerController, registerViewModel, () -> show(LOGIN));

        addScreen(loginView, LOGIN);
        addScreen(registerView, REGISTER);

        logoutSteps.add(() -> {
            loginViewModel.setState(new LoginState());
            registerViewModel.setState(new RegisterState());
            loginView.clearFields();
            registerView.clearFields();
        });
        return this;
    }

    // ------------------------------------------------------------------
    // Trips: create, list, edit, delete (Tommy)
    // ------------------------------------------------------------------

    public AppBuilder addTripManagement() {
        CreateTripViewModel createTripViewModel = new CreateTripViewModel();
        CreateTripController createTripController = new CreateTripController(
                new CreateTripInteractor(
                        tripGateway, new CreateTripPresenter(createTripViewModel)));

        getTripsViewModel = new GetTripsViewModel();
        getTripsController = new GetTripsController(
                new GetTripsInteractor(
                        tripGateway, new GetTripsPresenter(getTripsViewModel)));

        DeleteTripController deleteTripController = new DeleteTripController(
                new DeleteTripInteractor(
                        tripGateway,
                        new DeleteTripPresenter(getTripsViewModel),
                        packingGateway,
                        activityGateway));

        UpdateTripController updateTripController = new UpdateTripController(
                new UpdateTripInteractor(
                        tripGateway, new UpdateTripPresenter(getTripsViewModel)));

        createTripView = new CreateTripView(
                createTripController, createTripViewModel, userIdSupplier);
        createTripView.setOpenMyTrips(this::showMyTrips);

        // The packing checklist link is set in addPackingChecklist.
        myTripsView = new MyTripsView(
                getTripsController,
                deleteTripController,
                updateTripController,
                getTripsViewModel,
                userIdSupplier,
                tripId -> { });

        // My Trips has two tabs; History & Memories is added in addSavedTripsAndMemories.
        tripTabs = new RoamlyTabbedPane();
        tripTabs.addTab("Manage Trips", myTripsView);
        tripTabs.addChangeListener(event -> {
            if (!session.isLoggedIn()) {
                return;
            }
            if (tripTabs.getSelectedComponent() == myTripsView) {
                myTripsView.refreshTrips();
            } else if (savedTripsView != null
                    && tripTabs.getSelectedComponent() == savedTripsView) {
                savedTripsView.refreshTrips();
            }
        });

        addPage(createTripView, BACK_TO_HOME, this::showHome, CREATE_TRIP);
        addPage(tripTabs, BACK_TO_HOME, this::showHome, MY_TRIPS);

        logoutSteps.add(() -> {
            getTripsViewModel.setTrips(Collections.emptyList());
            getTripsViewModel.setError("");
            getTripsViewModel.firePropertyChanged();

            createTripViewModel.setTripId("");
            createTripViewModel.setDestination("");
            createTripViewModel.setStartDate("");
            createTripViewModel.setEndDate("");
            createTripViewModel.setSuccessMessage("");
            createTripViewModel.setError("");
            createTripViewModel.firePropertyChanged();
        });
        return this;
    }

    // ------------------------------------------------------------------
    // Packing checklist (Tommy) and packing progress (Miki)
    // ------------------------------------------------------------------

    public AppBuilder addPackingChecklist() {
        requireAdded(myTripsView, "addTripManagement");

        PackingChecklistViewModel packingViewModel = new PackingChecklistViewModel();

        CreatePackingItemController createController = new CreatePackingItemController(
                new CreatePackingItemInteractor(packingGateway, tripGateway,
                        new CreatePackingItemPresenter(packingViewModel)));
        GetPackingItemsController getController = new GetPackingItemsController(
                new GetPackingItemsInteractor(packingGateway, tripGateway,
                        new GetPackingItemsPresenter(packingViewModel)));
        UpdatePackingItemController updateController = new UpdatePackingItemController(
                new UpdatePackingItemInteractor(packingGateway, tripGateway,
                        new UpdatePackingItemPresenter(packingViewModel)));
        DeletePackingItemController deleteController = new DeletePackingItemController(
                new DeletePackingItemInteractor(packingGateway, tripGateway,
                        new DeletePackingItemPresenter(packingViewModel)));
        TogglePackingStatusController toggleController = new TogglePackingStatusController(
                new TogglePackingStatusInteractor(packingGateway, tripGateway,
                        new TogglePackingStatusPresenter(packingViewModel)));

        packingChecklistView = new PackingChecklistView(
                createController,
                getController,
                updateController,
                deleteController,
                packingViewModel,
                userIdSupplier,
                null);
        packingChecklistView.setToggleStatusController(toggleController);

        myTripsView.setOpenPackingChecklist(tripId -> {
            if (session.isLoggedIn()) {
                packingChecklistView.setTripId(tripId);
                show(PACKING);
            }
        });

        addPage(packingChecklistView, BACK_TO_MY_TRIPS, this::showMyTrips, PACKING);

        logoutSteps.add(() -> {
            packingChecklistView.setTripId(null);
            packingViewModel.setItems(Collections.emptyList());
            packingViewModel.setError("");
            packingViewModel.setSuccessMessage("");
            packingViewModel.firePropertyChanged();
        });
        return this;
    }

    // ------------------------------------------------------------------
    // Activity scheduling (Tommy)
    // ------------------------------------------------------------------

    public AppBuilder addActivityScheduling() {
        requireAdded(myTripsView, "addTripManagement");

        ActivitySchedulingViewModel activityViewModel = new ActivitySchedulingViewModel();

        CreateActivityController createController = new CreateActivityController(
                new CreateActivityInteractor(activityGateway, tripGateway,
                        new CreateActivityPresenter(activityViewModel)));
        GetActivitiesController getController = new GetActivitiesController(
                new GetActivitiesInteractor(activityGateway, tripGateway,
                        new GetActivitiesPresenter(activityViewModel)));
        UpdateActivityController updateController = new UpdateActivityController(
                new UpdateActivityInteractor(activityGateway, tripGateway,
                        new UpdateActivityPresenter(activityViewModel)));
        DeleteActivityController deleteController = new DeleteActivityController(
                new DeleteActivityInteractor(activityGateway, tripGateway,
                        new DeleteActivityPresenter(activityViewModel)));

        activitySchedulingView = new ActivitySchedulingView(
                createController,
                getController,
                updateController,
                deleteController,
                activityViewModel,
                userIdSupplier,
                null);

        myTripsView.setOpenActivities(trip -> {
            if (session.isLoggedIn()) {
                activitySchedulingView.setTrip(trip);
                if (recommendationsView != null) {
                    recommendationsView.setTripId(trip.getTripId());
                }
                show(ACTIVITIES);
            }
        });

        addPage(activitySchedulingView, BACK_TO_MY_TRIPS, this::showMyTrips, ACTIVITIES);

        logoutSteps.add(() -> activitySchedulingView.setTrip(null));
        return this;
    }

    // ------------------------------------------------------------------
    // Activity recommendations from Google Places (Tommy)
    // ------------------------------------------------------------------

    public AppBuilder addActivityRecommendations() {
        requireAdded(activitySchedulingView, "addActivityScheduling");

        // The rest of Roamly works without a key; a recommendation search then shows an error.
        String apiKey = System.getenv("GOOGLE_PLACES_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            apiKey = "AIzaSyCJunULPcNG52pGVvXMTfx-TRafcHU_6Xo";
        }
        boolean hasKey = apiKey != null && !apiKey.trim().isEmpty();

        PlacesGateway placesGateway = hasKey
                ? new GooglePlacesDataAccessObject(apiKey)
                : destination -> {
                    throw new IllegalStateException(
                            "no Google Places API key is set.");
                };
        GooglePlacePhotoService photoService =
                hasKey ? new GooglePlacePhotoService(apiKey) : null;

        ActivityRecommendationsViewModel viewModel = new ActivityRecommendationsViewModel();
        GetRecommendationsController controller = new GetRecommendationsController(
                new GetRecommendationsInteractor(tripGateway, placesGateway,
                        new GetRecommendationsPresenter(viewModel)));

        recommendationsView = new ActivityRecommendationsView(
                controller, viewModel, photoService, userIdSupplier);

        // Adding a recommended place reuses Activity Scheduling's create use case.
        recommendationsView.setAddToTrip(place -> {
            boolean added = activitySchedulingView.addRecommendedActivity(
                    recommendationsView,
                    place.getName(),
                    place.getAddress(),
                    place.getDescription());
            if (added) {
                show(ACTIVITIES);
            }
        });

        activitySchedulingView.setOpenRecommendations(() -> {
            if (session.isLoggedIn()) {
                show(RECOMMENDATIONS);
            }
        });

        addPage(recommendationsView, "Back to Activities",
                () -> showIfLoggedIn(ACTIVITIES), RECOMMENDATIONS);

        logoutSteps.add(() -> recommendationsView.setTripId(null));
        return this;
    }

    // ------------------------------------------------------------------
    // Travel journal: write entries, tag locations, export (Jeff)
    // ------------------------------------------------------------------

    public AppBuilder addJournal() {
        requireAdded(myTripsView, "addTripManagement");

        JournalViewModel journalViewModel = new JournalViewModel();

        WriteJournalEntryController writeController = new WriteJournalEntryController(
                new WriteJournalEntryInteractor(
                        journalGateway,
                        tripGateway,
                        new FilePhotoStorage(dataDirectory.resolve("photos")),
                        new WriteJournalEntryPresenter(journalViewModel)));

        // Works without a key; a location search then shows an error.
        SearchLocationController searchController = new SearchLocationController(
                new SearchLocationInteractor(
                        new GeoapifyMapGateway(System.getenv("GEOAPIFY_API_KEY")),
                        new SearchLocationPresenter(journalViewModel)));

        ExportJournalController exportController = new ExportJournalController(
                new ExportJournalInteractor(
                        journalGateway,
                        tripGateway,
                        new HtmlJournalExporter(),
                        new ExportJournalPresenter(journalViewModel)));

        journalView = new JournalView(
                writeController, searchController, exportController,
                journalViewModel, userIdSupplier);

        // The Journal hub lists the user's trips through the Get Trips use case.
        journalHubView = new JournalHubView(
                () -> {
                    if (!session.isLoggedIn()) {
                        return Collections.emptyList();
                    }
                    getTripsController.execute(session.getUserId());
                    return getTripsViewModel.getTrips();
                },
                trip -> openJournal(trip, true));

        myTripsView.setOpenJournal(trip -> openJournal(trip, false));

        addPage(journalHubView, BACK_TO_HOME, () -> show(DASHBOARD), JOURNAL_HUB);
        addPage(journalView, "Back", () -> {
            if (journalOpenedFromHub) {
                showJournalHub();
            } else {
                showMyTrips();
            }
        }, JOURNAL);

        logoutSteps.add(() -> journalView.setTripId(null));
        return this;
    }

    private void openJournal(Trip trip, boolean fromHub) {
        if (!session.isLoggedIn()) {
            show(LOGIN);
            return;
        }
        journalOpenedFromHub = fromHub;
        journalView.openTrip(trip);
        show(JOURNAL);
    }

    private void showJournalHub() {
        if (session.isLoggedIn()) {
            journalHubView.refreshTrips();
            show(JOURNAL_HUB);
        }
    }

    // ------------------------------------------------------------------
    // Saved trips and memories (Miki)
    // ------------------------------------------------------------------

    public AppBuilder addSavedTripsAndMemories() {
        requireAdded(tripTabs, "addTripManagement");

        ViewSavedTripsViewModel savedTripsViewModel = new ViewSavedTripsViewModel();
        ViewSavedTripsController savedTripsController = new ViewSavedTripsController(
                new ViewSavedTripsInteractor(
                        tripGateway, new ViewSavedTripsPresenter(savedTripsViewModel)));

        ViewTripMemoriesViewModel memoriesViewModel = new ViewTripMemoriesViewModel();
        ViewTripMemoriesController memoriesController = new ViewTripMemoriesController(
                new ViewTripMemoriesInteractor(
                        tripGateway,
                        journalGateway,
                        new ViewTripMemoriesPresenter(memoriesViewModel)));

        savedTripsView = new SavedTripsView(
                savedTripsController, savedTripsViewModel, userIdSupplier);
        TripMemoriesView tripMemoriesView = new TripMemoriesView(memoriesViewModel);

        tripTabs.addTab("History & Memories", savedTripsView);

        savedTripsView.setOpenTripDetails(trip -> {
            if (!session.isLoggedIn()) {
                show(LOGIN);
                return;
            }
            memoriesViewModel.clear();
            memoriesController.execute(session.getUserId(), trip.getTripId());
            show(TRIP_MEMORIES);
        });

        Runnable backToHistory = () -> {
            if (!session.isLoggedIn()) {
                memoriesViewModel.clear();
                show(LOGIN);
                return;
            }
            tripTabs.setSelectedComponent(savedTripsView);
            savedTripsView.refreshTrips();
            show(MY_TRIPS);
        };
        tripMemoriesView.setGoBack(backToHistory);

        addPage(tripMemoriesView, BACK_TO_MY_TRIPS, backToHistory, TRIP_MEMORIES);

        logoutSteps.add(() -> {
            savedTripsViewModel.setTrips(Collections.emptyList(), Collections.emptyList());
            memoriesViewModel.clear();
        });
        return this;
    }

    // ------------------------------------------------------------------
    // Currency conversion (Miki)
    // ------------------------------------------------------------------

    public AppBuilder addCurrencyConversion() {
        CurrencyConversionViewModel viewModel = new CurrencyConversionViewModel();
        CurrencyConversionController controller = new CurrencyConversionController(
                new CurrencyConversionInteractor(
                        new FrankfurterCurrencyGateway(),
                        new CurrencyConversionPresenter(viewModel)));

        addPage(new CurrencyConversionView(controller, viewModel),
                BACK_TO_HOME, this::showHome, CURRENCY);
        return this;
    }

    // ------------------------------------------------------------------
    // Weather forecast (Miki)
    // ------------------------------------------------------------------

    public AppBuilder addWeatherForecast() {
        WeatherForecastViewModel viewModel = new WeatherForecastViewModel();
        WeatherForecastController controller = new WeatherForecastController(
                new WeatherForecastInteractor(
                        new OpenMeteoWeatherGateway(),
                        new WeatherForecastPresenter(viewModel)));

        addPage(new WeatherForecastView(controller, viewModel),
                BACK_TO_HOME, this::showHome, WEATHER);
        return this;
    }

    // ------------------------------------------------------------------
    // Dashboard and logout (Andrew)
    // ------------------------------------------------------------------

    public AppBuilder addDashboard() {
        requireAdded(loginViewModel, "addLoginAndRegister");
        requireAdded(journalHubView, "addJournal");
        requireAdded(createTripView, "addTripManagement");

        DashboardView dashboardView = new DashboardView(
                this::showJournalHub,
                () -> showIfLoggedIn(CREATE_TRIP),
                this::showMyTrips,
                () -> showIfLoggedIn(CURRENCY),
                () -> showIfLoggedIn(WEATHER),
                this::logout);

        // Open the dashboard once the login use case reports success.
        loginViewModel.addPropertyChangeListener(event -> {
            LoginState state = loginViewModel.getState();
            if (state.isLoggedIn()) {
                session.login(state.getUserId(), state.getUsername());
                dashboardView.setUsername(session.getUsername());
                show(DASHBOARD);
            }
        });

        addScreen(dashboardView, DASHBOARD);
        logoutSteps.add(() -> dashboardView.setUsername(""));
        return this;
    }

    // Package-private so tests can check that logging out clears every feature.
    void logout() {
        session.logout();
        for (Runnable step : logoutSteps) {
            step.run();
        }
        show(LOGIN);
    }

    // ------------------------------------------------------------------
    // Building the window
    // ------------------------------------------------------------------

    /**
     * Returns the panel holding every screen, starting on the login screen.
     * Separate from {@link #build()} so tests can check the screens without opening a window.
     */
    JPanel buildScreens() {
        requireAdded(loginViewModel, "addLoginAndRegister");
        show(LOGIN);
        return cards;
    }

    public JFrame build() {
        JFrame frame = new JFrame("Roamly - Travel Planner & Journal");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(buildScreens());
        frame.setMinimumSize(new Dimension(760, 600));
        frame.setSize(940, 690);
        frame.setLocationRelativeTo(null);
        return frame;
    }

    List<String> getScreenNames() {
        return Collections.unmodifiableList(screenNames);
    }

    SessionManager getSession() {
        return session;
    }

    // ------------------------------------------------------------------
    // Navigation helpers
    // ------------------------------------------------------------------

    private void addScreen(JComponent screen, String name) {
        cards.add(screen, name);
        screenNames.add(name);
    }

    // Adds a screen wrapped in Roamly's page header with a back button.
    private void addPage(JComponent content, String backLabel, Runnable goBack, String name) {
        addScreen(RoamlyStyle.page(content, backLabel, goBack), name);
    }

    private void show(String name) {
        cardLayout.show(cards, name);
    }

    private void showIfLoggedIn(String name) {
        show(session.isLoggedIn() ? name : LOGIN);
    }

    private void showHome() {
        show(session.isLoggedIn() ? DASHBOARD : LOGIN);
    }

    private void showMyTrips() {
        if (!session.isLoggedIn()) {
            showHome();
            return;
        }
        tripTabs.setSelectedComponent(myTripsView);
        myTripsView.refreshTrips();
        show(MY_TRIPS);
    }

    private static void requireAdded(Object part, String method) {
        if (part == null) {
            throw new IllegalStateException("Call " + method + "() first.");
        }
    }
}
