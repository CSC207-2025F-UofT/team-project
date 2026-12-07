package view;

import data_access.*;
import entity.*;
import interface_adapter.browse_food.BrowseFoodController;
import interface_adapter.browse_food.BrowseFoodPresenter;
import interface_adapter.browse_food.BrowseFoodViewModel;
import interface_adapter.create_food.CreateFoodController;
import interface_adapter.create_food.CreateFoodPresenter;
import interface_adapter.create_food.CreateFoodViewModel;
import interface_adapter.expire_food.ExpireFoodEventPresenter;
import interface_adapter.manage_notification.ManageNotificationController;
import interface_adapter.manage_notification.ManageNotificationPresenter;
import interface_adapter.manage_notification.ManageNotificationViewModel;
import interface_adapter.notification_preferences.NotificationPreferenceController;
import interface_adapter.notification_preferences.NotificationPreferencePresenter;
import interface_adapter.notification_preferences.NotificationPreferenceViewModel;
import interface_adapter.report_food.ReportFoodEventController;
import interface_adapter.report_food.ReportFoodEventPresenter;
import interface_adapter.report_food.ReportFoodEventViewModel;
import interface_adapter.view_reports.ViewReportsController;
import interface_adapter.view_reports.ViewReportsPresenter;
import interface_adapter.view_reports.ViewReportsViewModel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import use_case.browse_food.BrowseFoodInteractor;
import use_case.create_food.CreateFoodInteractor;
import use_case.expire_food_event.ExpireFoodEventInteractor;
import use_case.generate_notification.GenerateNotificationInputBoundary;
import use_case.generate_notification.GenerateNotificationInteractor;
import use_case.manage_notification.ManageNotificationInteractor;
import use_case.manage_notification.NotificationRepository;
import use_case.notification_preferences.NotificationPreferenceInteractor;
import use_case.notification_preferences.NotificationPreferenceRepository;
import use_case.report_food_event.ReportFoodEventInteractor;
import use_case.view_reports.ViewReportsInteractor;
import view.browse_food.BrowseFoodView;
import view.create_food.CreateFoodView;
import view.notification.NotificationView;
import view.report_food.ReportFoodEventView;



/** Runs the browse food and notification use cases independently of unfinished features. */
public final class MainViewPreview {

  private MainViewPreview() {
  }

  /**
   * Starts the preview.
   *
   * @param args command-line arguments
   */
  public static void main(String[] args) {
    try {
      UIManager.setLookAndFeel(
          UIManager.getCrossPlatformLookAndFeelClassName());
    } catch (Exception exception) {
      exception.printStackTrace();
    }

    SwingUtilities.invokeLater(() -> {
      JFrame frame = new JFrame("FreeFood Tracker");

      // Load campus building data.
      JsonBuildingRepository buildingRepository =
          new JsonBuildingRepository();

      List<Building> buildings =
          buildingRepository.getAllBuildings();

      // Create the shared persistent food event repository.
      Path filePath = Path.of("food_data.json");

      boolean firstLaunch = !Files.exists(filePath);

      JsonFoodEventRepository repository =
              new JsonFoodEventRepository(filePath);

      if (firstLaunch) {
        for (FoodEvent event : createPreviewEvents(buildings)) {
          repository.save(event);
        }
      }

      // Create the distance calculation service.
      OpenRouteServiceDistanceCalculator distanceCalculator =
          new OpenRouteServiceDistanceCalculator();

      // Create the interface adapters and use case.
      BrowseFoodViewModel viewModel = new BrowseFoodViewModel();

      BrowseFoodPresenter presenter =
          new BrowseFoodPresenter(viewModel);

      BrowseFoodInteractor interactor =
          new BrowseFoodInteractor(
              repository,
              presenter,
              distanceCalculator);

      ExpireFoodEventPresenter expirePresenter =
              new ExpireFoodEventPresenter();

      ExpireFoodEventInteractor expireInteractor =
              new ExpireFoodEventInteractor(
                      repository,
                      expirePresenter
              );

      BrowseFoodController controller =
              new BrowseFoodController(
                      interactor,
                      expireInteractor
              );

      // Create and connect the report food event use case.
      ReportFoodEventViewModel reportViewModel =
              new ReportFoodEventViewModel();

      ReportFoodEventPresenter reportPresenter =
              new ReportFoodEventPresenter(reportViewModel);

      ReportFoodEventInteractor reportInteractor =
              new ReportFoodEventInteractor(
                      repository,
                      reportPresenter
              );

      ReportFoodEventController reportController =
              new ReportFoodEventController(reportInteractor);

      ReportFoodEventView reportView =
              new ReportFoodEventView(
                      reportController,
                      reportViewModel
              );

      // Create and connect the view reports use case.
      ViewReportsViewModel viewReportsViewModel =
              new ViewReportsViewModel();

      ViewReportsPresenter viewReportsPresenter =
              new ViewReportsPresenter(viewReportsViewModel);

      ViewReportsInteractor viewReportsInteractor =
              new ViewReportsInteractor(
                      repository,
                      viewReportsPresenter
              );

      ViewReportsController viewReportsController =
              new ViewReportsController(viewReportsInteractor);

      // Create and connect the Swing view.
      BrowseFoodView browseFoodView =
              new BrowseFoodView(
                      viewModel,
                      controller,
                      buildings,
                      reportView,
                      viewReportsController,
                      viewReportsViewModel
              );


      // Create shared persistent notification repositories.
      NotificationRepository notificationRepository =
              new JsonNotificationRepository(
                      Path.of("data", "notifications.json")
              );

      NotificationPreferenceRepository preferenceRepository =
              new JsonNotificationPreferenceRepository(
                      Path.of("data", "notification_preferences.json")
              );
      // Create GenerateNotification use case and inject the shared repositories..
      GenerateNotificationInputBoundary notificationInteractor =
              new GenerateNotificationInteractor(
                      preferenceRepository,
                      notificationRepository
              );

      // Create and connect the notification view using the shared repositories.
      NotificationView notificationView =
              createNotificationView(
                      buildings,
                      notificationRepository,
                      preferenceRepository
              );


      // Create Food ViewModel and Presenter
      CreateFoodViewModel createViewModel =
              new CreateFoodViewModel();

      CreateFoodPresenter createPresenter =
              new CreateFoodPresenter(createViewModel);



      // Create Food Interactor
      CreateFoodInteractor createInteractor =
              new CreateFoodInteractor(
                      repository,
                      createPresenter,
                      notificationInteractor
              );

      // Create Food Controller
      CreateFoodController createController =
              new CreateFoodController(createInteractor);

      // Create Food View
      CreateFoodView createFoodView =
              new CreateFoodView(
                      buildings,
                      createController,
                      createViewModel
              );

      frame.setContentPane(new MainView(browseFoodView, notificationView, createFoodView));
      frame.setSize(1000, 650);
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setLocationRelativeTo(null);

      // Load all available events when the application starts.
      controller.execute(
          "",
          "",
          Set.of(),
          Set.of(),
          false,
          null,
          null,
          null);

      frame.setVisible(true);
    });
  }

  /**
   * Creates the notification view and its required dependencies.
   *
   * @param buildings the available campus buildings
   * @param notificationRepository the repository used to store and retrieve notifications
   * @param preferenceRepository the repository used to store and retrieve notification preferences
   * @return the configured notification view
   */
  private static NotificationView createNotificationView(
          List<Building> buildings,
          NotificationRepository notificationRepository,
          NotificationPreferenceRepository preferenceRepository) {

    // Create ManageNotification ViewModel and Presenter.
    ManageNotificationViewModel manageViewModel =
            new ManageNotificationViewModel();

    ManageNotificationPresenter managePresenter =
            new ManageNotificationPresenter(manageViewModel);

    // Create ManageNotification Use Case.
    ManageNotificationInteractor manageInteractor =
            new ManageNotificationInteractor(
                    notificationRepository,
                    managePresenter
            );

    // Create ManageNotification Controller.
    ManageNotificationController manageController =
            new ManageNotificationController(manageInteractor);

    // Create NotificationPreference ViewModel and Presenter.
    NotificationPreferenceViewModel preferenceViewModel =
            new NotificationPreferenceViewModel();

    NotificationPreferencePresenter preferencePresenter =
            new NotificationPreferencePresenter(preferenceViewModel);

    // Create NotificationPreference Use Case.
    NotificationPreferenceInteractor preferenceInteractor =
            new NotificationPreferenceInteractor(
                    preferenceRepository,
                    preferencePresenter
            );

    // Create NotificationPreference Controller.
    NotificationPreferenceController preferenceController =
            new NotificationPreferenceController(preferenceInteractor);

    // Create and return the notification view.
    return new NotificationView(
            manageController,
            manageViewModel,
            preferenceController,
            preferenceViewModel,
            buildings
    );
  }

  /**
   * Creates sample food events for integration testing.
   *
   * @param buildings the available campus buildings
   * @return the sample food events
   */
  private static List<FoodEvent> createPreviewEvents(
      List<Building> buildings) {

    Building bahen = findBuilding(
        buildings, "Bahen Centre for Information Technology");

    Building robarts = findBuilding(
        buildings, "John P. Robarts Library Building");

    Building sidneySmith = findBuilding(
        buildings, "Sidney Smith Hall");

    LocalDateTime now = LocalDateTime.now();

    FoodEvent pizza = new FoodEvent(
        "preview-001",
        "Free Pizza",
        "Free pizza at a computer science student event.",
        new Location(bahen, "1170"),
        Set.of(FoodType.MEAL),
        Set.of(Subject.COMPUTER_SCIENCE),
        false,
        now.minusMinutes(10),
        now.plusHours(2));

    FoodEvent snacks = new FoodEvent(
        "preview-002",
        "Free Snacks",
        "Cookies and snacks available during a study session.",
        new Location(robarts, "301"),
        Set.of(FoodType.SNACK, FoodType.DESSERT),
        Set.of(Subject.GENERAL),
        false,
        now.minusMinutes(20),
        now.plusHours(1));

    FoodEvent coffee = new FoodEvent(
        "preview-003",
        "Free Coffee",
        "Coffee available at a mathematics networking event.",
        new Location(sidneySmith, "1080"),
        Set.of(FoodType.DRINK),
        Set.of(Subject.MATHEMATICS),
        true,
        now.minusMinutes(30),
        now.plusHours(3));

    return List.of(pizza, snacks, coffee);
  }

  /**
   * Finds a campus building by its name.
   *
   * @param buildings the available buildings
   * @param name the building name
   * @return the matching building
   */
  private static Building findBuilding(
      List<Building> buildings, String name) {

    return buildings.stream()
        .filter(building -> building.getBuildingName().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException(
            "Building not found: " + name));
  }
}