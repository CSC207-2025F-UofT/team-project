package app;


import javax.swing.plaf.basic.BasicTabbedPaneUI;

import interface_adapter.trip_memories.ViewSavedTripsController;
import interface_adapter.trip_memories.ViewSavedTripsPresenter;
import interface_adapter.trip_memories.ViewSavedTripsViewModel;
import use_case.trip_memories.ViewSavedTripsInteractor;
import view.SavedTripsView;

import interface_adapter.trip_memories.ViewTripMemoriesController;
import interface_adapter.trip_memories.ViewTripMemoriesPresenter;
import interface_adapter.trip_memories.ViewTripMemoriesViewModel;
import use_case.trip_memories.ViewTripMemoriesInteractor;
import view.TripMemoriesView;

import data_access.OpenMeteoWeatherGateway;
import interface_adapter.weather_forecast.WeatherForecastController;
import interface_adapter.weather_forecast.WeatherForecastPresenter;
import interface_adapter.weather_forecast.WeatherForecastViewModel;
import use_case.weather_forecast.WeatherForecastGateway;
import use_case.weather_forecast.WeatherForecastInputBoundary;
import use_case.weather_forecast.WeatherForecastInteractor;
import use_case.weather_forecast.WeatherForecastOutputBoundary;
import view.WeatherForecastView;

import data_access.FrankfurterCurrencyGateway;
import interface_adapter.currency_conversion.CurrencyConversionController;
import interface_adapter.currency_conversion.CurrencyConversionPresenter;
import interface_adapter.currency_conversion.CurrencyConversionViewModel;
import use_case.currency_conversion.CurrencyConversionGateway;
import use_case.currency_conversion.CurrencyConversionInputBoundary;
import use_case.currency_conversion.CurrencyConversionInteractor;
import use_case.currency_conversion.CurrencyConversionOutputBoundary;
import view.CurrencyConversionView;

import data_access.FileJournalDataAccessObject;
import data_access.FilePhotoStorage;
import data_access.GeoapifyMapGateway;
import data_access.HtmlJournalExporter;
import interface_adapter.journal.*;
import use_case.journal.*;
import view.JournalView;
import view.JournalHubView;

import data_access.FileUserDataAccessObject;
import data_access.PasswordHasher;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;

import interface_adapter.register.RegisterController;
import interface_adapter.register.RegisterPresenter;
import interface_adapter.register.RegisterState;
import interface_adapter.register.RegisterViewModel;

import use_case.login.LoginInteractor;
import use_case.register.RegisterInteractor;

import view.LoginView;
import view.RegisterView;
import view.DashboardView;
import view.RoamlyStyle;

import javax.swing.*;
import java.awt.*;
import java.nio.file.Path;
import java.nio.file.Paths;

import data_access.FileTripDataAccessObject;

import interface_adapter.trip_management.*;

import use_case.trip_management.*;

import view.CreateTripView;
import view.MyTripsView;

import java.util.function.Supplier;

import data_access.FilePackingDataAccessObject;

import interface_adapter.packing_checklist.*;
import use_case.packing_checklist.*;

import view.PackingChecklistView;
import data_access.FileActivityDataAccessObject;
import interface_adapter.activity_scheduling.*;
import use_case.activity_scheduling.*;
import view.ActivitySchedulingView;

import interface_adapter.packing_progress.TogglePackingStatusController;
import interface_adapter.packing_progress.TogglePackingStatusPresenter;
import use_case.packing_progress.TogglePackingStatusInteractor;

import data_access.GooglePlacesDataAccessObject;
import data_access.GooglePlacePhotoService;

import use_case.activity_recommendation.PlacesGateway;
import use_case.activity_recommendation.GetRecommendationsInteractor;

import interface_adapter.activity_recommendation.GetRecommendationsController;
import interface_adapter.activity_recommendation.GetRecommendationsPresenter;
import interface_adapter.activity_recommendation.ActivityRecommendationsViewModel;

import view.ActivityRecommendationsView;


public class Main {

    private static final Path DATA_DIRECTORY = Paths.get("data");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::createAndShow);
    }

    private static void createAndShow() {

        // Shared account storage and password hashing.
        FileUserDataAccessObject userDataAccess =
                new FileUserDataAccessObject(
                        DATA_DIRECTORY.resolve("users.json"));

        PasswordHasher passwordHasher = new PasswordHasher();
        SessionManager sessionManager = new SessionManager();
        // Application navigation.
        CardLayout cardLayout = new CardLayout();
        JPanel cards = new JPanel(cardLayout);


        //Logout cleanup hook.
        final Runnable[] clearUc3OnLogout = {() -> {}};

        //Unified My Trips tabs.
        JTabbedPane tripTabs = new JTabbedPane();


        // Shared Trip Management storage.
        TripGateway tripGateway =
                new FileTripDataAccessObject(
                        DATA_DIRECTORY.resolve("trips.json"));

        PackingGateway packingGateway =
                new FilePackingDataAccessObject(
                        DATA_DIRECTORY.resolve("packing.json"));


// Shared Activity Scheduling storage.
        ActivityGateway activityGateway =
                new FileActivityDataAccessObject(
                        DATA_DIRECTORY.resolve("activities.json"));

        // Google Places recommendations. The rest of Roamly remains usable
        // without an API key; a recommendation search will show an error.
        String placesApiKey = "AIzaSyCJunULPcNG52pGVvXMTfx-TRafcHU_6Xo";

        System.out.println(
                "Google Places API Key detected: "
                        + (placesApiKey != null
                        && !placesApiKey.trim().isEmpty())
        );

        PlacesGateway placesGateway =
                placesApiKey == null || placesApiKey.trim().isEmpty()
                        ? destination -> {
                    throw new IllegalStateException(
                            "Google Places API key is not configured.");
                }
                        : new GooglePlacesDataAccessObject(placesApiKey);

        GooglePlacePhotoService placePhotoService =
                placesApiKey == null || placesApiKey.trim().isEmpty()
                        ? null
                        : new GooglePlacePhotoService(placesApiKey);



        // Use the currently logged-in user's ID.
        Supplier<String> userIdSupplier =
                () -> sessionManager.isLoggedIn()
                        ? sessionManager.getUserId()
                        : null;

        // Create Trip use case.
        CreateTripViewModel createTripViewModel =
                new CreateTripViewModel();

        CreateTripOutputBoundary createTripPresenter =
                new CreateTripPresenter(createTripViewModel);

        CreateTripInputBoundary createTripInteractor =
                new CreateTripInteractor(
                        tripGateway, createTripPresenter);

        CreateTripController createTripController =
                new CreateTripController(createTripInteractor);

        CreateTripView createTripView =
                new CreateTripView(
                        createTripController,
                        createTripViewModel,
                        userIdSupplier);

        // Get Trips use case.
        GetTripsViewModel getTripsViewModel =
                new GetTripsViewModel();

        GetTripsOutputBoundary getTripsPresenter =
                new GetTripsPresenter(getTripsViewModel);

        GetTripsInputBoundary getTripsInteractor =
                new GetTripsInteractor(
                        tripGateway, getTripsPresenter);

        GetTripsController getTripsController =
                new GetTripsController(getTripsInteractor);

        // Delete Trip use case.
        DeleteTripOutputBoundary deleteTripPresenter =
                new DeleteTripPresenter(getTripsViewModel);



        DeleteTripInputBoundary deleteTripInteractor =
                new DeleteTripInteractor(
                        tripGateway,
                        deleteTripPresenter,
                        packingGateway,
                        activityGateway);

        DeleteTripController deleteTripController =
                new DeleteTripController(deleteTripInteractor);



        // Update Trip use case.
        UpdateTripOutputBoundary updateTripPresenter =
                new UpdateTripPresenter(getTripsViewModel);

        UpdateTripInputBoundary updateTripInteractor =
                new UpdateTripInteractor(
                        tripGateway, updateTripPresenter);

        UpdateTripController updateTripController =
                new UpdateTripController(updateTripInteractor);




        PackingChecklistViewModel packingViewModel =
                new PackingChecklistViewModel();

// Create Packing Item
        CreatePackingItemController createPackingController =
                new CreatePackingItemController(
                        new CreatePackingItemInteractor(
                                packingGateway,
                                tripGateway,
                                new CreatePackingItemPresenter(
                                        packingViewModel)));

// Get Packing Items
        GetPackingItemsController getPackingController =
                new GetPackingItemsController(
                        new GetPackingItemsInteractor(
                                packingGateway,
                                tripGateway,
                                new GetPackingItemsPresenter(
                                        packingViewModel)));

// Update Packing Item
        UpdatePackingItemController updatePackingController =
                new UpdatePackingItemController(
                        new UpdatePackingItemInteractor(
                                packingGateway,
                                tripGateway,
                                new UpdatePackingItemPresenter(
                                        packingViewModel)));

// Delete Packing Item
        DeletePackingItemController deletePackingController =
                new DeletePackingItemController(
                        new DeletePackingItemInteractor(
                                packingGateway,
                                tripGateway,
                                new DeletePackingItemPresenter(
                                        packingViewModel)));

// Packing Checklist View
        PackingChecklistView packingChecklistView =
                new PackingChecklistView(
                        createPackingController,
                        getPackingController,
                        updatePackingController,
                        deletePackingController,
                        packingViewModel,
                        userIdSupplier,
                        null
                );

        // US3 - Packing Progress
        TogglePackingStatusController togglePackingController =
            new TogglePackingStatusController(
                new TogglePackingStatusInteractor(
                    packingGateway,
                    tripGateway,
                    new TogglePackingStatusPresenter(
                        packingViewModel)
                )
            );

        packingChecklistView.setToggleStatusController(
            togglePackingController);



// =====================================================
// US4 - Activity Scheduling
// =====================================================

        ActivitySchedulingViewModel activityViewModel =
                new ActivitySchedulingViewModel();

// Create Activity
        CreateActivityController createActivityController =
                new CreateActivityController(
                        new CreateActivityInteractor(
                                activityGateway,
                                tripGateway,
                                new CreateActivityPresenter(
                                        activityViewModel)));

// Get Activities
        GetActivitiesController getActivitiesController =
                new GetActivitiesController(
                        new GetActivitiesInteractor(
                                activityGateway,
                                tripGateway,
                                new GetActivitiesPresenter(
                                        activityViewModel)));

// Update Activity
        UpdateActivityController updateActivityController =
                new UpdateActivityController(
                        new UpdateActivityInteractor(
                                activityGateway,
                                tripGateway,
                                new UpdateActivityPresenter(
                                        activityViewModel)));

// Delete Activity
        DeleteActivityController deleteActivityController =
                new DeleteActivityController(
                        new DeleteActivityInteractor(
                                activityGateway,
                                tripGateway,
                                new DeleteActivityPresenter(
                                        activityViewModel)));

// Activity Scheduling Screen
        ActivitySchedulingView activitySchedulingView =
                new ActivitySchedulingView(
                        createActivityController,
                        getActivitiesController,
                        updateActivityController,
                        deleteActivityController,
                        activityViewModel,
                        userIdSupplier,
                        null
                );


        // Recommendations use case + UI (separate from saved activities).
        ActivityRecommendationsViewModel recommendationViewModel =
                new ActivityRecommendationsViewModel();

        GetRecommendationsController recommendationController =
                new GetRecommendationsController(
                        new GetRecommendationsInteractor(
                                tripGateway,
                                placesGateway,
                                new GetRecommendationsPresenter(
                                        recommendationViewModel)));

        ActivityRecommendationsView recommendationsView =
                new ActivityRecommendationsView(
                        recommendationController,
                        recommendationViewModel,
                        placePhotoService,
                        userIdSupplier);

        // Reuse US4's activity creation controller for recommended places.
        recommendationsView.setAddToTrip(activity -> {
            if (!sessionManager.isLoggedIn()) {
                JOptionPane.showMessageDialog(
                        recommendationsView, "Please log in first.");
                return;
            }

            String tripId = recommendationsView.getTripId();
            String userId = userIdSupplier.get();
            if (tripId == null || tripId.trim().isEmpty()
                    || userId == null || userId.trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                        recommendationsView, "Please select a trip.");
                return;
            }

            entity.Trip selectedTrip = tripGateway.findById(tripId);
            if (selectedTrip == null
                    || !userId.equals(selectedTrip.getUserId())) {
                JOptionPane.showMessageDialog(
                        recommendationsView, "Trip unavailable.");
                return;
            }

            // Start within the actual trip dates (not today's date).
            java.time.LocalDate suggestedDate =
                    java.time.LocalDate.now();
            if (suggestedDate.isBefore(selectedTrip.getStartDate())
                    || suggestedDate.isAfter(selectedTrip.getEndDate())) {
                suggestedDate = selectedTrip.getStartDate();
            }

            JTextField nameField = new JTextField(activity.getName(), 22);
            JTextField dateField = new JTextField(
                    suggestedDate.toString(), 22);
            JTextField startField = new JTextField("09:00", 22);
            JTextField endField = new JTextField("10:00", 22);
            JTextField locationField = new JTextField(
                    activity.getAddress(), 22);
            JTextField descriptionField = new JTextField(
                    activity.getDescription(), 22);

            JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
            form.add(new JLabel("Activity Name:"));
            form.add(nameField);
            form.add(new JLabel("Date (yyyy-MM-dd):"));
            form.add(dateField);
            form.add(new JLabel("Start Time (HH:mm):"));
            form.add(startField);
            form.add(new JLabel("End Time (HH:mm):"));
            form.add(endField);
            form.add(new JLabel("Location:"));
            form.add(locationField);
            form.add(new JLabel("Description:"));
            form.add(descriptionField);

            if (JOptionPane.showConfirmDialog(
                    recommendationsView, form, "Add Recommended Activity",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
                return;
            }

            try {
                java.time.LocalDate date = java.time.LocalDate.parse(
                        dateField.getText().trim());
                java.time.LocalTime start = java.time.LocalTime.parse(
                        startField.getText().trim());
                java.time.LocalTime end = java.time.LocalTime.parse(
                        endField.getText().trim());

                // Clear a previous presentation error before this call.
                activityViewModel.setError("");
                activityViewModel.setSuccessMessage("");
                createActivityController.execute(
                        userId, tripId, nameField.getText().trim(), date,
                        start, end, locationField.getText().trim(),
                        descriptionField.getText().trim());

                if (!activityViewModel.getError().isEmpty()) {
                    JOptionPane.showMessageDialog(
                            recommendationsView, activityViewModel.getError(),
                            "Unable to Add Activity", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (activityViewModel.getSuccessMessage().isEmpty()) {
                    JOptionPane.showMessageDialog(
                            recommendationsView, "Activity was not confirmed saved.",
                            "Unable to Add Activity", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                activitySchedulingView.refreshActivities();
                cardLayout.show(cards, "activities");
            } catch (java.time.format.DateTimeParseException e) {
                JOptionPane.showMessageDialog(
                        recommendationsView,
                        "Enter a date (yyyy-MM-dd) and times (HH:mm).",
                        "Invalid Date or Time", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                        recommendationsView, "Unable to add activity.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        MyTripsView myTripsView =
                new MyTripsView(
                        getTripsController,
                        deleteTripController,
                        updateTripController,
                        getTripsViewModel,
                        userIdSupplier,
                        selectedTripId -> {
                            if (sessionManager.isLoggedIn()) {
                                packingChecklistView.setTripId(
                                        selectedTripId);

                                cardLayout.show(
                                        cards, "packingChecklist");
                            }
                        }
                );


        createTripView.setOpenMyTrips(() -> {
            if (sessionManager.isLoggedIn()) {
                tripTabs.setSelectedIndex(0);
                myTripsView.refreshTrips();
                cardLayout.show(cards, "myTrips");
            }
        });



        myTripsView.setOpenActivities(selectedTripId -> {
            if (sessionManager.isLoggedIn()) {
                activitySchedulingView.setTripId(selectedTripId);
                recommendationsView.setTripId(selectedTripId);
                cardLayout.show(cards, "activities");
            }
        });



        activitySchedulingView.setOpenRecommendations(() -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "recommendations");
            }
        });

        // Jeff - Journal use cases (write entry, tag location, export).
        FileJournalDataAccessObject journalGateway =
            new FileJournalDataAccessObject(
                DATA_DIRECTORY.resolve("journal.json"));

        JournalViewModel journalViewModel = new JournalViewModel();

        WriteJournalEntryController writeJournalController =
                new WriteJournalEntryController(
                        new WriteJournalEntryInteractor(
                                journalGateway,
                                tripGateway,
                                new FilePhotoStorage(
                                        DATA_DIRECTORY.resolve("photos")),
                                new WriteJournalEntryPresenter(
                                        journalViewModel)));

        // Works without a key; a location search then shows an error.
        SearchLocationController searchLocationController =
                new SearchLocationController(
                        new SearchLocationInteractor(
                                new GeoapifyMapGateway(
                                        System.getenv("GEOAPIFY_API_KEY")),
                                new SearchLocationPresenter(
                                        journalViewModel)));

        ExportJournalController exportJournalController =
                new ExportJournalController(
                        new ExportJournalInteractor(
                                journalGateway,
                                tripGateway,
                                new HtmlJournalExporter(),
                                new ExportJournalPresenter(
                                        journalViewModel)));

        JournalView journalView =
                new JournalView(
                        writeJournalController,
                        searchLocationController,
                        exportJournalController,
                        journalViewModel,
                        userIdSupplier);

        // Track where the Journal editor was opened from.
        final boolean[] journalOpenedFromHub = {false};

        // Travel Journal Hub: select a trip before writing.
        JournalHubView journalHubView = new JournalHubView(
            () -> {
                String userId = userIdSupplier.get();

                if (userId == null) {
                    return java.util.Collections.emptyList();
                }

                return tripGateway.findByUserId(userId);
            },
            selectedTripId -> {
                if (!sessionManager.isLoggedIn()) {
                    cardLayout.show(cards, "login");
                    return;
                }

                journalOpenedFromHub[0] = true;

                // Reuse Jeff's existing Journal editor.
                journalView.setTripId(selectedTripId);

                // Choose a valid date for the selected trip.
                entity.Trip selectedTrip =
                    tripGateway.findById(selectedTripId);

                java.time.LocalDate today =
                    java.time.LocalDate.now();

                if (selectedTrip != null
                    && (today.isBefore(selectedTrip.getStartDate())
                    || today.isAfter(selectedTrip.getEndDate()))) {
                    journalView.setDate(
                        selectedTrip.getStartDate());
                }

                cardLayout.show(cards, "journal");
            }
        );


        myTripsView.setOpenJournal(selectedTripId -> {
            if (sessionManager.isLoggedIn()) {
                journalOpenedFromHub[0] = false;
                journalView.setTripId(selectedTripId);

                // Start on today if it is during the trip, otherwise on the trip's first day.
                entity.Trip trip = tripGateway.findById(selectedTripId);
                java.time.LocalDate today = java.time.LocalDate.now();

                if (trip != null
                        && (today.isBefore(trip.getStartDate())
                        || today.isAfter(trip.getEndDate()))) {
                    journalView.setDate(trip.getStartDate());
                }

                cardLayout.show(cards, "journal");
            }
        });

        // Login use case.
        LoginViewModel loginViewModel = new LoginViewModel();

        LoginPresenter loginPresenter =
                new LoginPresenter(loginViewModel);

        LoginInteractor loginInteractor =
                new LoginInteractor(
                        userDataAccess,
                        loginPresenter,
                        passwordHasher);

        LoginController loginController =
                new LoginController(loginInteractor);

        // Registration use case.
        RegisterViewModel registerViewModel =
                new RegisterViewModel();

        RegisterPresenter registerPresenter =
                new RegisterPresenter(registerViewModel);

        RegisterInteractor registerInteractor =
                new RegisterInteractor(
                        userDataAccess,
                        registerPresenter,
                        passwordHasher);

        RegisterController registerController =
                new RegisterController(registerInteractor);

        // Login and registration screens.
        LoginView loginView = new LoginView(
                loginController,
                loginViewModel,
                () -> cardLayout.show(cards, "register"));

        RegisterView registerView = new RegisterView(
                registerController,
                registerViewModel,
                () -> cardLayout.show(cards, "login"));


        // Currency Conversion use case.
        CurrencyConversionViewModel currencyViewModel =
                new CurrencyConversionViewModel();

        CurrencyConversionOutputBoundary currencyPresenter =
                new CurrencyConversionPresenter(currencyViewModel);

        CurrencyConversionGateway currencyGateway =
                new FrankfurterCurrencyGateway();

        CurrencyConversionInputBoundary currencyInteractor =
                new CurrencyConversionInteractor(
                        currencyGateway, currencyPresenter);

        CurrencyConversionController currencyController =
                new CurrencyConversionController(currencyInteractor);

        CurrencyConversionView currencyView =
                new CurrencyConversionView(
                        currencyController, currencyViewModel);


        // Weather Forecast use case.
        WeatherForecastViewModel weatherViewModel =
                new WeatherForecastViewModel();

        WeatherForecastOutputBoundary weatherPresenter =
                new WeatherForecastPresenter(weatherViewModel);

        WeatherForecastGateway weatherGateway =
                new OpenMeteoWeatherGateway();

        WeatherForecastInputBoundary weatherInteractor =
                new WeatherForecastInteractor(
                        weatherGateway, weatherPresenter);

        WeatherForecastController weatherController =
                new WeatherForecastController(weatherInteractor);

        WeatherForecastView weatherView =
                new WeatherForecastView(
                        weatherController, weatherViewModel);


// ======================================
// UC3 - Saved Trips & Memories
// ======================================

        ViewSavedTripsViewModel savedTripsViewModel =
            new ViewSavedTripsViewModel();

        ViewSavedTripsPresenter savedTripsPresenter =
            new ViewSavedTripsPresenter(savedTripsViewModel);

        ViewSavedTripsInteractor savedTripsInteractor =
            new ViewSavedTripsInteractor(
                tripGateway,
                savedTripsPresenter
            );

        ViewSavedTripsController savedTripsController =
            new ViewSavedTripsController(savedTripsInteractor);

        SavedTripsView savedTripsView =
            new SavedTripsView(
                savedTripsController,
                savedTripsViewModel,
                userIdSupplier
            );

        // Trip Overview & Memory Gallery.
        ViewTripMemoriesViewModel tripMemoriesViewModel = new ViewTripMemoriesViewModel();
        ViewTripMemoriesPresenter tripMemoriesPresenter = new ViewTripMemoriesPresenter(
                tripMemoriesViewModel
            );

        ViewTripMemoriesInteractor tripMemoriesInteractor =
            new ViewTripMemoriesInteractor(
                tripGateway,
                journalGateway,
                tripMemoriesPresenter
            );

        ViewTripMemoriesController tripMemoriesController =
            new ViewTripMemoriesController(
                tripMemoriesInteractor
            );

        TripMemoriesView tripMemoriesView = new TripMemoriesView(tripMemoriesViewModel);

        // Open the selected trip's memories.
        savedTripsView.setOpenTripDetails(trip -> {
            if (!sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "login");
                return;
            }

            tripMemoriesViewModel.clear();
            tripMemoriesController.execute(
                userIdSupplier.get(),
                trip.getTripId()
            );
            cardLayout.show(cards, "tripMemories");
        });

        // Return to the History & Memories tab.
        tripMemoriesView.setGoBack(() -> {
            if (!sessionManager.isLoggedIn()) {
                tripMemoriesViewModel.clear();
                cardLayout.show(cards, "login");
                return;
            }

            tripTabs.setSelectedIndex(1);
            savedTripsView.refreshTrips();

            cardLayout.show(cards, "myTrips");
        });

        // Clear user-specific UC3 state on logout.
        clearUc3OnLogout[0] = () -> {
            savedTripsViewModel.setTrips(
                java.util.Collections.emptyList(),
                java.util.Collections.emptyList()
            );
            tripMemoriesViewModel.clear();
        };

        // Personalized dashboard.
        DashboardView dashboardView = new DashboardView(
                // Open Journal: pick a trip first, then click its Journal button.

                // Travel Journal -> Journey Cards
                () -> {
                    if (sessionManager.isLoggedIn()) {
                        journalHubView.refreshTrips();
                        cardLayout.show(cards, "journalHub");
                    }
                },


            // Open Create Trip
                () -> {
                    if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "createTrip");
                    }
                },

                // Open My Trips
                () -> {
                    if (sessionManager.isLoggedIn()) {
                        tripTabs.setSelectedIndex(0);
                        myTripsView.refreshTrips();
                        cardLayout.show(cards, "myTrips");
                    }
                },

                 // Open Currency Conversion
                () -> {
                    if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "currency");
                    }
                },

                // Open Weather Forecast (Miki US6)
                () -> {
                    if (sessionManager.isLoggedIn()) {
                        cardLayout.show(cards, "weather");
                    }
                },

                // Logout
                () -> {
                    sessionManager.logout();
                    clearUc3OnLogout[0].run();

                    packingChecklistView.setTripId(null);
                    activitySchedulingView.setTripId(null);
                    recommendationsView.setTripId(null);
                    journalView.setTripId(null);

                    packingViewModel.setItems(
                            java.util.Collections.emptyList());

                    packingViewModel.setError("");
                    packingViewModel.setSuccessMessage("");
                    packingViewModel.firePropertyChanged();


                    loginViewModel.setState(new LoginState());
                    registerViewModel.setState(new RegisterState());

                    loginView.clearFields();
                    registerView.clearFields();

                    // Clear Trip Management state on logout.
                    getTripsViewModel.setTrips(
                            java.util.Collections.emptyList());
                    getTripsViewModel.setError("");
                    getTripsViewModel.firePropertyChanged();

                    createTripViewModel.setTripId("");
                    createTripViewModel.setDestination("");
                    createTripViewModel.setStartDate("");
                    createTripViewModel.setEndDate("");
                    createTripViewModel.setSuccessMessage("");
                    createTripViewModel.setError("");
                    createTripViewModel.firePropertyChanged();

                    dashboardViewReset(cards);
                    cardLayout.show(cards, "login");
                }
        );




        // Navigate to dashboard after successful login.
        loginViewModel.addPropertyChangeListener(event -> {
            LoginState state = loginViewModel.getState();

            if (state.isLoggedIn()) {
                sessionManager.login(
                        state.getUserId(),
                        state.getUsername());

                dashboardView.setUsername(
                        sessionManager.getUsername());

                cardLayout.show(cards, "dashboard");
            }
        });

        // Journal screen navigation.
        JPanel journalPanel = new JPanel(new BorderLayout());

        JButton journalBackButton = new JButton("Back to My Trips");

        journalBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                myTripsView.refreshTrips();
                cardLayout.show(cards, "myTrips");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        journalPanel.add(journalBackButton, BorderLayout.NORTH);
        journalPanel.add(journalView, BorderLayout.CENTER);



        // Create Trip screen navigation (Tommy US1).
        JPanel createTripPanel = new JPanel(new BorderLayout());

        JButton createTripBackButton =
                new JButton("Back to Dashboard");

        createTripBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        createTripPanel.add(
                createTripBackButton, BorderLayout.NORTH);
        createTripPanel.add(
                createTripView, BorderLayout.CENTER);

        // Unified My Trips Navigation
        tripTabs.addTab("Manage Trips", myTripsView);
        tripTabs.addTab("History & Memories", savedTripsView);

        tripTabs.setFont(new Font(
            "SansSerif", Font.BOLD, 16));

        tripTabs.setFocusable(false);
        tripTabs.setOpaque(false);
        tripTabs.setBackground(
            new Color(248, 249, 253));

        tripTabs.setUI(new BasicTabbedPaneUI() {

            private final Color selectedColor =
                new Color(105, 91, 190);

            private final Color unselectedColor =
                new Color(236, 232, 250);

            @Override
            protected void installDefaults() {
                super.installDefaults();

                tabInsets = new Insets(8, 22, 8, 22);
                selectedTabPadInsets =
                    new Insets(0, 0, 0, 0);
                tabAreaInsets =
                    new Insets(10, 18, 0, 18);
                contentBorderInsets =
                    new Insets(0, 0, 0, 0);
            }

            @Override
            protected void paintTabBackground(
                Graphics g, int placement, int index,
                int x, int y, int w, int h,
                boolean selected) {

                g.setColor(selected
                    ? selectedColor
                    : unselectedColor);

                g.fillRoundRect(
                    x + 2, y + 4,
                    w - 4, h - 6,
                    14, 14);
            }

            @Override
            protected void paintText(
                Graphics g, int placement,
                Font font, FontMetrics metrics,
                int index, String title,
                Rectangle textRect,
                boolean selected) {

                g.setFont(font);
                g.setColor(selected
                    ? Color.WHITE
                    : selectedColor);

                g.drawString(
                    title,
                    textRect.x,
                    textRect.y + metrics.getAscent());
            }

            @Override
            protected void paintFocusIndicator(
                Graphics g, int placement,
                Rectangle[] rects, int index,
                Rectangle iconRect,
                Rectangle textRect,
                boolean selected) {
                // No focus outline.
            }

            @Override
            protected void paintContentBorder(
                Graphics g, int placement,
                int selectedIndex) {
                // No default border.
            }
        });

// Refresh whichever tab the user selects.
        tripTabs.addChangeListener(e -> {
            if (!sessionManager.isLoggedIn()) {
                return;
            }

            if (tripTabs.getSelectedIndex() == 0) {
                myTripsView.refreshTrips();
            } else if (tripTabs.getSelectedIndex() == 1) {
                savedTripsView.refreshTrips();
            }
        });

        tripTabs.setSelectedIndex(0);


        // My Trips screen navigation
        JPanel myTripsPanel = new JPanel(new BorderLayout());

        JButton myTripsBackButton =
                new JButton("Back to Dashboard");

        myTripsBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        myTripsPanel.add(
            myTripsBackButton, BorderLayout.NORTH);
        myTripsPanel.add(
            tripTabs, BorderLayout.CENTER);

        // Currency Conversion navigation
        JPanel currencyPanel = new JPanel(new BorderLayout());

        JButton currencyBackButton =
                new JButton("Back to Dashboard");

        currencyBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        currencyPanel.add(
                currencyBackButton, BorderLayout.NORTH);
        currencyPanel.add(
                currencyView, BorderLayout.CENTER);

        // Weather Forecast navigation
        JPanel weatherPanel = new JPanel(new BorderLayout());

        JButton weatherBackButton =
                new JButton("Back to Dashboard");

        weatherBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "dashboard");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        weatherPanel.add(
                weatherBackButton, BorderLayout.NORTH);
        weatherPanel.add(
                weatherView, BorderLayout.CENTER);


// Packing Checklist screen navigation.
        JPanel packingPanel = new JPanel(new BorderLayout());

        JButton packingBackButton =
                new JButton("Back to My Trips");

        packingBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                myTripsView.refreshTrips();
                cardLayout.show(cards, "myTrips");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        packingPanel.add(
                packingBackButton, BorderLayout.NORTH);


        packingPanel.add(
                packingChecklistView, BorderLayout.CENTER);


        JPanel activitiesPanel = new JPanel(new BorderLayout());

        JButton activitiesBackButton =
                new JButton("Back to My Trips");

        activitiesBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                myTripsView.refreshTrips();
                cardLayout.show(cards, "myTrips");
            } else {
                cardLayout.show(cards, "login");
            }
        });

        activitiesPanel.add(
                activitiesBackButton, BorderLayout.NORTH);

        activitiesPanel.add(
                activitySchedulingView, BorderLayout.CENTER);

        // Recommendation results screen and return navigation.
        JPanel recommendationsPanel = new JPanel(new BorderLayout());
        JButton recommendationsBackButton =
                new JButton("Back to Activities");
        recommendationsBackButton.addActionListener(e -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "activities");
            } else {
                cardLayout.show(cards, "login");
            }
        });
        recommendationsPanel.add(
                recommendationsBackButton, BorderLayout.NORTH);
        recommendationsPanel.add(
                recommendationsView, BorderLayout.CENTER);


        // Navigation shared by Roamly pages.
        Runnable showHome = () ->
            cardLayout.show(
                cards,
                sessionManager.isLoggedIn()
                    ? "dashboard" : "login");

        Runnable showMyTrips = () -> {
            if (sessionManager.isLoggedIn()) {
                tripTabs.setSelectedIndex(0);
                myTripsView.refreshTrips();
                cardLayout.show(cards, "myTrips");
            } else {
                showHome.run();
            }
        };

        Runnable showActivities = () -> {
            if (sessionManager.isLoggedIn()) {
                cardLayout.show(cards, "activities");
            } else {
                showHome.run();
            }
        };

        // Register application screens.
        cards.add(loginView, "login");
        cards.add(registerView, "register");
        cards.add(dashboardView, "dashboard");

        // Travel Journal trip selection page.
        cards.add(
            RoamlyStyle.page(
                journalHubView,
                "Back to Home",
                () -> cardLayout.show(cards, "dashboard")
            ),
            "journalHub"
        );

        cards.add(
            RoamlyStyle.page(
                journalView,
                "Back",
                () -> {
                    if (journalOpenedFromHub[0]) {
                        journalHubView.refreshTrips();
                        cardLayout.show(cards, "journalHub");
                    } else {
                        showMyTrips.run();
                    }
                }),
            "journal");

        cards.add(
            RoamlyStyle.page(
                createTripView,
                "Back to Home",
                showHome),
            "createTrip");

        //Both tabs remain in My Trips.
        cards.add(
            RoamlyStyle.page(
                tripTabs,
                "Back to Home",
                showHome),
            "myTrips");

        //Trip Overview / Memory Gallery.
        cards.add(
            RoamlyStyle.page(
                tripMemoriesView,
                "Back to My Trips",
                () -> {
                    tripTabs.setSelectedIndex(1);
                    savedTripsView.refreshTrips();
                    cardLayout.show(cards, "myTrips");
                }),
            "tripMemories");

        cards.add(
            RoamlyStyle.page(
                packingChecklistView,
                "Back to My Trips",
                showMyTrips),
            "packingChecklist");

        cards.add(
            RoamlyStyle.page(
                activitySchedulingView,
                "Back to My Trips",
                showMyTrips),
            "activities");

        cards.add(
            RoamlyStyle.page(
                recommendationsView,
                "Back to Activities",
                showActivities),
            "recommendations");

        cards.add(
            RoamlyStyle.page(
                currencyView,
                "Back to Home",
                showHome),
            "currency");

        cards.add(
            RoamlyStyle.page(
                weatherView,
                "Back to Home",
                showHome),
            "weather");



        // Create the application window.
        JFrame frame = new JFrame("Roamly - Travel Planner & Journal");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(cards);
        frame.setMinimumSize(new Dimension(760, 600));
        frame.setSize(940, 690);
        frame.setLocationRelativeTo(null);

        cardLayout.show(cards, "login");

        frame.setVisible(true);
    }

    private static void dashboardViewReset(JPanel cards) {
        for (Component component : cards.getComponents()) {
            if (component instanceof DashboardView) {
                ((DashboardView) component).setUsername("");
            }
        }
    }
}
