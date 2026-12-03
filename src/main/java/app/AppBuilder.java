package app;

import interface_adapter.map.MapController;
import interface_adapter.map.MapPresenter;
import interface_adapter.map.MapViewModel;
import java.awt.BorderLayout;

import javax.swing.JComponent;
import javax.swing.JFrame;

import data_access.SqliteDataAccessObject;
import data_access.StorageResolver;
import data_access.image.ImageImporter;
import data_access.image.ImageReader;
import data_access.image.ImageResolver;
import data_access.api.NominatimGeocoder;
import interface_adapter.ViewManagerModel;
import interface_adapter.ViewNames;
import interface_adapter.dashboard.DashboardController;
import interface_adapter.dashboard.DashboardPresenter;
import interface_adapter.dashboard.DashboardViewModel;
import interface_adapter.import_photos.ImportPhotosController;
import interface_adapter.import_photos.ImportPhotosPresenter;
import interface_adapter.import_photos.ImportPhotosViewModel;
import interface_adapter.manipulate_trips.ManipulateTripsController;
import interface_adapter.manipulate_trips.ManipulateTripsPresenter;
import interface_adapter.manipulate_trips.TripDetailsViewModel;
import interface_adapter.manipulate_trips.TripListViewModel;
import interface_adapter.load_photos.LoadPhotoController;
import interface_adapter.load_photos.LoadPhotoPresenter;
import interface_adapter.load_photos.PhotoImageViewModel;
import use_case.UuidGenerator;
import use_case.dashboard.AnalyticsInteractor;
import use_case.import_photos.ImportPhotosInteractor;
import use_case.manipulate_trips.ManipulateTripsInputBoundary;
import use_case.manipulate_trips.ManipulateTripsInteractor;
import use_case.manipulate_trips.ManipulateTripsOutputBoundary;
import use_case.load_photos.LoadPhotoInputBoundary;
import use_case.load_photos.LoadPhotoInteractor;
import use_case.load_photos.LoadPhotoOutputBoundary;
import view.ImportPhotosView;
import use_case.map.MapInputBoundary;
import use_case.map.MapInteractor;
import view.NavigationBar;
import view.TripListView;
import view.TripDetailsView;
import view.ViewManager;
import view.dashboard.DashboardView;
import view.components.ThumbnailCache;
import view.map.MapView;

/**
 * Composition Root. Only place that creates concrete classes and connects them.
 * Use: new AppBuilder().addTripListView().addMapView()...build()
 */
public class AppBuilder {
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ViewManager viewManager = new ViewManager(viewManagerModel);
    private final NavigationBar navigationBar = new NavigationBar(viewManagerModel);

    // Storage: SQLite
    private final StorageResolver storageResolver = new StorageResolver();
    private final SqliteDataAccessObject dataAccess = new SqliteDataAccessObject(
            storageResolver.getDirectory().resolve("journeye.db").toString());
    private final UuidGenerator idGenerator = new UuidGenerator();
    private final ImageResolver imageResolver = new ImageResolver(storageResolver);
    private final ImageImporter imageImporter = new ImageImporter(imageResolver, idGenerator);
    private final ImageReader imageReader = new ImageReader(imageResolver);
    private final NominatimGeocoder geocoder = new NominatimGeocoder();

    // Photo loading, shared by every view that shows photos.
    private final PhotoImageViewModel photoImageViewModel = new PhotoImageViewModel();
    private final ThumbnailCache thumbnailCache = buildThumbnailCache();
    private final ThumbnailCache mapCache = buildMapThumbnailCache();

    private TripListViewModel tripListViewModel;
    private TripListView tripListView;
    private TripDetailsViewModel tripDetailsViewModel;
    private TripDetailsView tripDetailsView;

    private ThumbnailCache buildThumbnailCache() {
        LoadPhotoOutputBoundary presenter = new LoadPhotoPresenter(photoImageViewModel);
        LoadPhotoInputBoundary interactor = new LoadPhotoInteractor(dataAccess, imageReader, presenter);

        return new ThumbnailCache(96, 300, photoImageViewModel, new LoadPhotoController(interactor));
    }

    private ThumbnailCache buildMapThumbnailCache() {
        return new ThumbnailCache(200, 50, photoImageViewModel,
                new LoadPhotoController(new LoadPhotoInteractor(dataAccess, imageReader,
                        new LoadPhotoPresenter(photoImageViewModel))));
    }

    public AppBuilder addImportPhotosView() {
        ImportPhotosViewModel viewModel = new ImportPhotosViewModel();
        ImportPhotosPresenter presenter = new ImportPhotosPresenter(viewModel);
        ImportPhotosInteractor interactor = new ImportPhotosInteractor(
            imageImporter, geocoder, geocoder, dataAccess, dataAccess, idGenerator, presenter
        );
        ImportPhotosController controller = new ImportPhotosController(interactor);
        ImportPhotosView view = new ImportPhotosView(viewModel, controller);

        return addScreen("Import Photos", ViewNames.IMPORT_PHOTOS, view);
    }

    public AppBuilder addTripListView() {
        tripListViewModel = new TripListViewModel();
        tripListView = new TripListView(tripListViewModel, thumbnailCache);

        return addScreen("Trips", ViewNames.TRIPS, tripListView);
    }

    public AppBuilder addTripDetailsView() {
        tripDetailsViewModel = new TripDetailsViewModel();
        tripDetailsView = new TripDetailsView(tripDetailsViewModel, viewManagerModel, thumbnailCache);
        viewManager.addView(ViewNames.TRIP_DETAILS, tripDetailsView);

        return this;
    }

    public AppBuilder addManipulateTripsUseCase() {
        ManipulateTripsOutputBoundary presenter = 
                new ManipulateTripsPresenter(tripListViewModel, tripDetailsViewModel, viewManagerModel);
        ManipulateTripsInputBoundary interactor = new ManipulateTripsInteractor(dataAccess, dataAccess, presenter,
                idGenerator);
        ManipulateTripsController controller = new ManipulateTripsController(interactor);
        tripListView.setManipulateTripsController(controller);
        tripDetailsView.setManipulateTripsController(controller);

        return this;
    }

    public AppBuilder addMapView() {
        MapViewModel viewModel = new MapViewModel();
        MapInputBoundary interactor = new MapInteractor(dataAccess, dataAccess, new MapPresenter(viewModel));
        MapController controller = new MapController(interactor);
        return addScreen("Map", ViewNames.MAP, new MapView(viewModel, controller, mapCache));
    }

    public AppBuilder addDashBoardView() {
        DashboardViewModel dashboardViewModel = new DashboardViewModel();
        DashboardPresenter dashboardPresenter = new DashboardPresenter(dashboardViewModel);
        AnalyticsInteractor analyticsUseCase = new AnalyticsInteractor(dataAccess, dataAccess, dashboardPresenter);
        DashboardController dashboardController = new DashboardController(analyticsUseCase);

        return addScreen("Dashboard", ViewNames.DASHBOARD, new DashboardView(dashboardViewModel, dashboardController));
    }

    private AppBuilder addScreen(String label, String viewName, JComponent view) {
        viewManager.addView(viewName, view);
        navigationBar.addNavItem(label, viewName);

        return this;
    }

    public JFrame build() {
        JFrame frame = new JFrame("Journeye");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(navigationBar, BorderLayout.WEST);
        frame.add(viewManager.getCardPanel(), BorderLayout.CENTER);
        frame.setSize(1100, 720);
        frame.setLocationRelativeTo(null);

        viewManagerModel.setActiveView(ViewNames.TRIPS);

        return frame;
    }
}
