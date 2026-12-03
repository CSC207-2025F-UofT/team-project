package use_case.generate_notification;

import data_access.InMemoryNotificationPreferenceRepository;
import data_access.InMemoryNotificationRepository;
import entity.Building;
import entity.FoodEvent;
import entity.FoodType;
import entity.Location;
import entity.Notification;
import entity.NotificationPreference;
import entity.Subject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class GenerateNotificationInteractorTest {

  private InMemoryNotificationPreferenceRepository preferenceRepository;
  private InMemoryNotificationRepository notificationRepository;
  private GenerateNotificationInputBoundary interactor;

  private FoodEvent matchingEvent;

  @BeforeEach
  void setUp() {
    preferenceRepository =
            new InMemoryNotificationPreferenceRepository();

    notificationRepository =
            new InMemoryNotificationRepository();

    interactor = new GenerateNotificationInteractor(
            preferenceRepository,
            notificationRepository
    );

    matchingEvent = createEvent(
            "001",
            "Free Pizza at Bahen",
            Set.of(FoodType.MEAL),
            Set.of(Subject.COMPUTER_SCIENCE),
            "Bahen Centre",
            false
    );
  }

  /**
   * Creates a sample FoodEvent for testing.
   *
   * @param eventId the event ID
   * @param title the event title
   * @param foodTypes the food types associated with the event
   * @param subjects the related subjects
   * @param buildingName the building where the event takes place
   * @param registrationRequired whether registration is required
   * @return the created FoodEvent
   */
  private FoodEvent createEvent(
          String eventId,
          String title,
          Set<FoodType> foodTypes,
          Set<Subject> subjects,
          String buildingName,
          boolean registrationRequired) {

    Building building = new Building(
            "ba",
            buildingName,
            43.6596,
            -79.3977
    );

    Location location = new Location(building, "2250");

    return new FoodEvent(
            eventId,
            title,
            "Free food for students!",
            location,
            foodTypes,
            subjects,
            registrationRequired,
            LocalDateTime.now(),
            LocalDateTime.now().plusHours(2)
    );
  }

  @Test
  void testNoPreferenceSaved() {
    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testEmptyPreferencesDoNotGenerateNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(),
                    Set.of(),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testMatchingFoodTypeGeneratesNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(FoodType.MEAL),
                    Set.of(),
                    Set.of(),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    List<Notification> notifications =
            notificationRepository.findAll();

    assertEquals(1, notifications.size());
    assertSame(matchingEvent, notifications.get(0).getFoodEvent());
    assertFalse(notifications.get(0).isRead());
  }

  @Test
  void testNonMatchingFoodTypeDoesNotGenerateNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(FoodType.DRINK),
                    Set.of(),
                    Set.of(),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testNonMatchingSubjectDoesNotGenerateNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(Subject.ENGINEERING),
                    Set.of(),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testNonMatchingBuildingDoesNotGenerateNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(),
                    Set.of("Myhal Centre"),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testMatchingMultiplePreferencesGeneratesNotification() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(FoodType.MEAL, FoodType.SNACK),
                    Set.of(Subject.COMPUTER_SCIENCE),
                    Set.of("Bahen Centre"),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertEquals(1, notificationRepository.findAll().size());
  }

  @Test
  void testBuildingNameMatchingIsCaseInsensitive() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(),
                    Set.of("bahen centre"),
                    false
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertEquals(1, notificationRepository.findAll().size());
  }

  @Test
  void testNoRegistrationOnlyMatchesEventsWithoutRegistration() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(),
                    Set.of(),
                    true
            );

    preferenceRepository.save(preference);

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertEquals(1, notificationRepository.findAll().size());
  }

  @Test
  void testRegistrationRequiredEventDoesNotMatchNoRegistrationPreference() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(),
                    Set.of(),
                    Set.of(),
                    true
            );

    preferenceRepository.save(preference);

    FoodEvent registeredEvent = createEvent(
            "002",
            "Free Pizza with Registration",
            Set.of(FoodType.MEAL),
            Set.of(Subject.COMPUTER_SCIENCE),
            "Bahen Centre",
            true
    );

    // Act
    interactor.execute(new GenerateNotificationInputData(registeredEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testAllSelectedCategoriesMustMatch() {
    // Arrange
    NotificationPreference preference =
            new NotificationPreference(
                    Set.of(FoodType.MEAL),
                    Set.of(Subject.ENGINEERING),
                    Set.of("Bahen Centre"),
                    false
            );

    preferenceRepository.save(preference);

    // Food type and building match, but subject does not.

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    assertTrue(notificationRepository.findAll().isEmpty());
  }

  @Test
  void testGeneratedNotificationContainsCompleteFoodEvent() {
    // Arrange
    preferenceRepository.save(
            new NotificationPreference(
                    Set.of(FoodType.MEAL),
                    Set.of(),
                    Set.of(),
                    false
            )
    );

    // Act
    interactor.execute(new GenerateNotificationInputData(matchingEvent));

    // Assert
    Notification notification =
            notificationRepository.findAll().get(0);

    assertSame(matchingEvent, notification.getFoodEvent());
    assertEquals(
            "Free Pizza at Bahen",
            notification.getFoodEvent().getTitle()
    );
    assertFalse(notification.isRead());
    assertNotNull(notification.getNotificationId());
    assertNotNull(notification.getCreatedAt());
  }
}
