package use_case.manage_notification;

import data_access.InMemoryNotificationRepository;
import entity.Building;
import entity.FoodEvent;
import entity.FoodType;
import entity.Location;
import entity.Notification;
import entity.Subject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ManageNotificationInteractorTest {

  private InMemoryNotificationRepository repository;
  private ManageNotificationInteractor interactor;

  private ManageNotificationOutputData outputData;

  private Notification notification1;
  private Notification notification2;

  /**
   * Initializes the repository, presenter, and interactor before each test.
   */
  @BeforeEach
  void setUp() {
    repository = new InMemoryNotificationRepository();
    initializeInteractor();

    FoodEvent event1 = createEvent("001", "Free Pizza at Bahen");
    FoodEvent event2 = createEvent("002", "Free Sandwich at Myhal");

    notification1 = new Notification(
            "notification001",
            event1,
            LocalDateTime.now()
    );

    notification2 = new Notification(
            "notification002",
            event2,
            LocalDateTime.now()
    );

    repository.save(notification1);
    repository.save(notification2);
  }

  /**
   * Initializes the interactor with a simple output boundary
   * that captures the output data for testing.
   */
  private void initializeInteractor() {
    outputData = null;

    ManageNotificationOutputBoundary presenter =
            data -> outputData = data;

    interactor = new ManageNotificationInteractor(
            repository,
            presenter
    );
  }

  /**
   * Creates a sample FoodEvent for testing.
   *
   * @param eventId the event identifier
   * @param title the event title
   * @return the sample food event
   */
  private FoodEvent createEvent(String eventId, String title) {
    Building building = new Building(
            "ba",
            "Bahen Centre",
            43.6596,
            -79.3977
    );

    Location location = new Location(building, "2250");

    return new FoodEvent(
            eventId,
            title,
            "Free food for students!",
            location,
            Set.of(FoodType.MEAL),
            Set.of(Subject.COMPUTER_SCIENCE),
            false,
            LocalDateTime.now(),
            LocalDateTime.now().plusHours(2)
    );
  }

  /**
   * Requests all notifications from the interactor.
   *
   * @return the notifications returned through the output boundary
   */
  private List<Notification> getNotifications() {
    interactor.execute(
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.GET_NOTIFICATIONS,
                    null
            )
    );

    return outputData.getNotifications();
  }

  @Test
  void testGetAllNotifications() {
    // Act
    List<Notification> notifications = getNotifications();

    // Assert
    assertEquals(2, notifications.size());
    assertEquals(
            "Free Pizza at Bahen",
            notifications.get(0).getFoodEvent().getTitle()
    );
    assertEquals(
            "Free Sandwich at Myhal",
            notifications.get(1).getFoodEvent().getTitle()
    );
  }

  @Test
  void testGetNotificationsWhenEmpty() {
    // Arrange
    repository = new InMemoryNotificationRepository();
    initializeInteractor();

    // Act
    List<Notification> notifications = getNotifications();

    // Assert
    assertTrue(notifications.isEmpty());
  }

  @Test
  void testMarkNotificationAsRead() {
    // Act
    interactor.execute(
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.MARK_AS_READ,
                    "notification001"
            )
    );

    // Assert
    assertTrue(notification1.isRead());
  }

  @Test
  void testMarkAsReadDoesNotChangeOtherNotifications() {
    // Act
    interactor.execute(
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.MARK_AS_READ,
                    "notification001"
            )
    );

    // Assert
    assertTrue(notification1.isRead());
    assertFalse(notification2.isRead());
  }

  @Test
  void testMarkNonExistingNotificationAsRead() {
    // Act
    assertDoesNotThrow(() ->
            interactor.execute(
                    new ManageNotificationInputData(
                            ManageNotificationInputData.Action.MARK_AS_READ,
                            "unknown"
                    )
            )
    );

    // Assert
    assertFalse(notification1.isRead());
    assertFalse(notification2.isRead());
  }

  @Test
  void testDeleteNotification() {
    // Act
    interactor.execute(
            new ManageNotificationInputData(
                    ManageNotificationInputData.Action.DELETE_NOTIFICATION,
                    "notification001"
            )
    );

    // Assert
    List<Notification> notifications =
            outputData.getNotifications();

    assertEquals(1, notifications.size());
    assertEquals(
            "notification002",
            notifications.get(0).getNotificationId()
    );
  }

  @Test
  void testDeleteNonExistingNotification() {
    // Act
    assertDoesNotThrow(() ->
            interactor.execute(
                    new ManageNotificationInputData(
                            ManageNotificationInputData.Action.DELETE_NOTIFICATION,
                            "unknown"
                    )
            )
    );

    // Assert
    assertEquals(2, outputData.getNotifications().size());
  }
}