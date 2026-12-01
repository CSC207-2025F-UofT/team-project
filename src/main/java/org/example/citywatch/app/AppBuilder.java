package org.example.citywatch.app;

import java.awt.BorderLayout;
import java.nio.file.Path;
import java.util.Objects;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import org.example.citywatch.data_access.incidents.FileIncidentCache;
import org.example.citywatch.data_access.road.TorontoRoadRestrictionsFeed;
import org.example.citywatch.data_access.ttc.TtcAlertsFeed;
import org.example.citywatch.interface_adapter.refresh_reports.RefreshReportsController;
import org.example.citywatch.interface_adapter.refresh_reports.RefreshReportsPresenter;
import org.example.citywatch.interface_adapter.refresh_reports.RefreshReportsViewModel;
import org.example.citywatch.use_case.gateway.IncidentCache;
import org.example.citywatch.use_case.gateway.IncidentFeed;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsInteractor;
import org.example.citywatch.use_case.refresh_reports.ReportChangeDetector;
import org.example.citywatch.data_access.profile.FileProfileRepository;
import org.example.citywatch.interface_adapter.saved_locations.SavedLocationsController;
import org.example.citywatch.interface_adapter.saved_locations.SavedLocationsPresenter;
import org.example.citywatch.interface_adapter.saved_locations.SavedLocationsViewModel;
import org.example.citywatch.use_case.gateway.ProfileRepository;
import org.example.citywatch.use_case.saved_locations.SavedLocationsInteractor;
import org.example.citywatch.view.MainWindow;
import org.example.citywatch.view.saved_locations.SavedLocationsView;
import org.example.citywatch.interface_adapter.incident_preferences.IncidentPreferencesController;
import org.example.citywatch.interface_adapter.incident_preferences.IncidentPreferencesPresenter;
import org.example.citywatch.interface_adapter.incident_preferences.IncidentPreferencesViewModel;
import org.example.citywatch.use_case.incident_preferences.IncidentPreferencesInteractor;
import org.example.citywatch.view.incident_preferences.IncidentPreferencesView;

import org.example.citywatch.data_access.ttc.TtcRouteStationCatalog;
import org.example.citywatch.interface_adapter.transit_subscriptions.TransitSubscriptionsController;
import org.example.citywatch.interface_adapter.transit_subscriptions.TransitSubscriptionsPresenter;
import org.example.citywatch.interface_adapter.transit_subscriptions.TransitSubscriptionsViewModel;
import org.example.citywatch.use_case.transit_subscriptions.TransitSubscriptionsInteractor;
import org.example.citywatch.view.transit_subscriptions.TransitSubscriptionsView;

public final class AppBuilder {
    // Share this repository with every feature that reads or changes the profile.
    private final ProfileRepository profileRepository;
    // Share this cache with every feature that reads reports (dashboard, TTC view, bookmarks).
    private final IncidentCache incidentCache;
    // One refresh shared by every view with a refresh button; pass both to those views.
    private final RefreshReportsViewModel refreshViewModel = new RefreshReportsViewModel();
    private final RefreshReportsController refreshController;

    public AppBuilder() {
        this(new FileProfileRepository(dataFile("profile.properties")),
                new FileIncidentCache(dataFile("incidents.properties")),
                List.of(new TorontoRoadRestrictionsFeed(), new TtcAlertsFeed()));
    }

    public AppBuilder(ProfileRepository profileRepository, IncidentCache incidentCache,
                      List<IncidentFeed> feeds) {
        this.profileRepository = Objects.requireNonNull(profileRepository);
        this.incidentCache = Objects.requireNonNull(incidentCache);
        this.refreshController = createRefreshController(feeds);
    }

    public JFrame build() {
        MainWindow window = new MainWindow();
        SavedLocationsView savedLocations = createSavedLocationsView();
        IncidentPreferencesView preferences = createIncidentPreferencesView();
        TransitSubscriptionsView transitSubscriptions = createTransitSubscriptionsView();

        // Replace placeholders with wired feature views as they become available.
        window.addView("Saved Locations", savedLocations);
        window.addView("Incident Preferences", preferences);
        window.addView("TTC Subscriptions", transitSubscriptions);
        window.addView("Road Dashboard",
                placeholder("The road dashboard is coming soon."));
        window.addView("TTC Disruptions",
                placeholder("TTC disruptions are coming soon."));
        window.addView("Bookmarks",
                placeholder("Bookmarks are coming soon."));

        window.pack();
        window.setLocationRelativeTo(null);
        savedLocations.loadLocations();
        preferences.loadPreferences();
        transitSubscriptions.loadSubscriptions();
        return window;
    }

    private SavedLocationsView createSavedLocationsView() {
        SavedLocationsViewModel viewModel = new SavedLocationsViewModel();
        SavedLocationsPresenter presenter = new SavedLocationsPresenter(viewModel);
        SavedLocationsInteractor interactor =
                new SavedLocationsInteractor(profileRepository, presenter);
        SavedLocationsController controller =
                new SavedLocationsController(interactor);

        return new SavedLocationsView(controller, viewModel);
    }

    private IncidentPreferencesView createIncidentPreferencesView() {
        IncidentPreferencesViewModel viewModel =
                new IncidentPreferencesViewModel();
        IncidentPreferencesPresenter presenter =
                new IncidentPreferencesPresenter(viewModel);
        IncidentPreferencesInteractor interactor =
                new IncidentPreferencesInteractor(profileRepository, presenter);
        IncidentPreferencesController controller =
                new IncidentPreferencesController(interactor);

        return new IncidentPreferencesView(controller, viewModel);
    }

    private TransitSubscriptionsView createTransitSubscriptionsView() {
        TransitSubscriptionsViewModel viewModel = new TransitSubscriptionsViewModel();
        TransitSubscriptionsPresenter presenter = new TransitSubscriptionsPresenter(viewModel);
        TransitSubscriptionsInteractor interactor = new TransitSubscriptionsInteractor(
                profileRepository, new TtcRouteStationCatalog(), presenter);
        TransitSubscriptionsController controller = new TransitSubscriptionsController(interactor);

        return new TransitSubscriptionsView(controller, viewModel);
    }

    private JPanel placeholder(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(message, SwingConstants.CENTER), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Builds the shared refresh slice: fetches run on one thread per source,
     * and the refresh itself runs on a background thread so the window never freezes.
     */
    private RefreshReportsController createRefreshController(List<IncidentFeed> feeds) {
        RefreshReportsPresenter presenter =
                new RefreshReportsPresenter(refreshViewModel, ZoneId.systemDefault());
        RefreshReportsInteractor interactor = new RefreshReportsInteractor(
                feeds, incidentCache, new ReportChangeDetector(), presenter,
                daemonPool("citywatch-fetch", Math.max(1, feeds.size())));
        return new RefreshReportsController(interactor, daemonPool("citywatch-refresh", 1));
    }

    /**
     * A fixed thread pool whose threads do not keep the app running after the window closes.
     */
    private static ExecutorService daemonPool(String name, int threads) {
        return Executors.newFixedThreadPool(threads, task -> {
            Thread thread = new Thread(task, name);
            thread.setDaemon(true);
            return thread;
        });
    }

    private static Path dataFile(String name) {
        return Path.of(System.getProperty("user.home"), ".citywatch", name);
    }
}
