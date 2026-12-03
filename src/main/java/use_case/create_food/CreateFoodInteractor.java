package use_case.create_food;

import entity.FoodEvent;
import java.time.LocalDateTime;
import java.util.UUID;
import use_case.generate_notification.GenerateNotificationInputBoundary;
import use_case.generate_notification.GenerateNotificationInputData;

/**
 * Interactor responsible for creating food events.
 */
public class CreateFoodInteractor implements CreateFoodInputBoundary {

  private final CreateFoodDataAccessInterface dataAccess;
  private final CreateFoodOutputBoundary presenter;
  private final GenerateNotificationInputBoundary notificationInteractor;

  /**
   * Construct a CreateFoodInteractor object.
   *
   * @param dataAccess the interface used to save food events
   * @param presenter the output boundary for handling success or failure
   * @param notificationInteractor the interactor used to generate notifications
   */
  public CreateFoodInteractor(
            CreateFoodDataAccessInterface dataAccess,
            CreateFoodOutputBoundary presenter,
            GenerateNotificationInputBoundary notificationInteractor) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
    this.notificationInteractor = notificationInteractor;
  }

  /**
   * Validates the input information, creates and saves a new food event.
   *
   * @param inputData the information needed to create a food event
   */
  @Override
  public void execute(CreateFoodInputData inputData) {

    // Check title
    if (inputData.getTitle() == null
                || inputData.getTitle().isBlank()) {
      presenter.prepareFailView("Title cannot be empty");
      return;
    }

    // Check location
    if (inputData.getLocation() == null
                || inputData.getLocation().getBuilding() == null) {
      presenter.prepareFailView("Location is required");
      return;
    }

    // Check if expiration time is null
    if (inputData.getExpiresAt() == null) {
      presenter.prepareFailView(
              "Expiration time cannot be empty");
      return;
    }

    // Check if expiration time is in future
    LocalDateTime createdAt = LocalDateTime.now();

    if (!inputData.getExpiresAt().isAfter(createdAt)) {
      presenter.prepareFailView(
                    "Expiration time must be in the future");
      return;
    }

    // Generate an ID
    String eventId = UUID.randomUUID().toString();

    // Create FoodEvent
    FoodEvent event = new FoodEvent(
                eventId,
                inputData.getTitle(),
                inputData.getDescription(),
                inputData.getLocation(),
                inputData.getFoodTypes(),
                inputData.getRelatedSubjects(),
                inputData.isRegistrationRequired(),
                createdAt,
                inputData.getExpiresAt()
    );

    // Save the event
    dataAccess.save(event);

    // Generate notification
    GenerateNotificationInputData notificationInputData =
            new GenerateNotificationInputData(event);
    notificationInteractor.execute(notificationInputData);

    // Return success result
    CreateFoodOutputData outputData =
                new CreateFoodOutputData(
                        eventId,
                        inputData.getTitle()
    );

    presenter.prepareSuccessView(outputData);
  }
}

