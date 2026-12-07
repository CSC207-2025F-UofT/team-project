package use_case.create_food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entity.Building;
import entity.FoodEvent;
import entity.Location;
import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.Test;

import use_case.generate_notification.GenerateNotificationInputBoundary;
import use_case.generate_notification.GenerateNotificationInputData;

public class CreateFoodInteractorTest {

  @Test
  void testEmptyTitle() {
    // Input data with an empty title.
    CreateFoodInputData inputData = new CreateFoodInputData(
            "",
            "Free pizza",
            null,
            Set.of(),
            Set.of(),
            false,
            LocalDateTime.now().plusDays(1)
    );

    // Whether the event has been saved.
    final FoodEvent[] savedEvent = {null};
      CreateFoodDataAccessInterface dataAccess =
              new CreateFoodDataAccessInterface() {
                  @Override
                  public void save(FoodEvent event) {
                      savedEvent[0] = event;
                  }
              };

    // Check the correct error message.
    final String[] errorMessage = {null};
    CreateFoodOutputBoundary presenter = new CreateFoodOutputBoundary() {
            @Override
            public void prepareSuccessView(CreateFoodOutputData outputData) {
            }
            @Override
            public void prepareFailView(String message) {
                errorMessage[0] = message;
            }
    };

    // Input validation will fail, so no notification is needed.
    CreateFoodInteractor interactor =
            new CreateFoodInteractor(dataAccess, presenter, null);
    interactor.execute(inputData);

    // Verify that the event was not saved.
    assertEquals("Title cannot be empty", errorMessage[0]);
    assertNull(savedEvent[0]);
  }

  @Test
  void testNullLocation() {

    // Input data without a location.
    CreateFoodInputData inputData = new CreateFoodInputData(
            "Free Pizza",
            "Free pizza at UofT",
            null,
            Set.of(),
            Set.of(),
            false,
            LocalDateTime.now().plusDays(1)
    );

    // Whether the event has been saved.
    final FoodEvent[] savedEvent = {null};
    CreateFoodDataAccessInterface dataAccess =
            new CreateFoodDataAccessInterface() {
                @Override
                public void save(FoodEvent event) {
                    savedEvent[0] = event;
                }
            };

    // Check the error Message.
    final String[] errorMessage = {null};
    CreateFoodOutputBoundary presenter = new CreateFoodOutputBoundary() {
                @Override
                public void prepareSuccessView(CreateFoodOutputData outputData) {
                }
                @Override
                public void prepareFailView(String message) {
                    errorMessage[0] = message;
                }
            };

    // Input validation will fail, so no notification is needed.
    CreateFoodInteractor interactor =
            new CreateFoodInteractor(dataAccess, presenter, null);
    interactor.execute(inputData);

    // Verify that the event was not saved.
    assertEquals("Location is required", errorMessage[0]);
    assertNull(savedEvent[0]);
  }

    @Test
    void testInvalidExpirationTime() {
        // Create a valid location.
        Building building =
                new Building("001", "Bahen Centre", 43.66, -79.39);

        Location location = new Location(building, "1170");

        // Input data with an expiration time in the past.
        CreateFoodInputData inputData = new CreateFoodInputData(
                "Free Pizza",
                "Free pizza at UofT",
                location,
                Set.of(),
                Set.of(),
                false,
                LocalDateTime.now().minusDays(1)
        );

        // Whether the event has been saved.
        final FoodEvent[] savedEvent = {null};

        CreateFoodDataAccessInterface dataAccess =
                new CreateFoodDataAccessInterface() {
                    @Override
                    public void save(FoodEvent event) {
                        savedEvent[0] = event;
                    }
                };

        // Check the error message.
        final String[] errorMessage = {null};

        CreateFoodOutputBoundary presenter =
                new CreateFoodOutputBoundary() {
                    @Override
                    public void prepareSuccessView(
                            CreateFoodOutputData outputData) {
                    }

                    @Override
                    public void prepareFailView(String message) {
                        errorMessage[0] = message;
                    }
                };

        // Invalid expiration time prevents notification generation.
        CreateFoodInteractor interactor =
                new CreateFoodInteractor(dataAccess, presenter, null);

        interactor.execute(inputData);

        // Verify the failure.
        assertEquals(
                "Expiration time must be in the future",
                errorMessage[0]
        );
        assertNull(savedEvent[0]);
    }

    @Test
    void testSuccessfulCreation() {
        // Create valid input data.
        Building building =
                new Building("001", "Bahen Centre", 43.66, -79.39);

        Location location = new Location(building, "1170");

        CreateFoodInputData inputData = new CreateFoodInputData(
                "Free Pizza",
                "Free pizza at UofT",
                location,
                Set.of(),
                Set.of(),
                false,
                LocalDateTime.now().plusDays(1)
        );

        // Store the saved event.
        final FoodEvent[] savedEvent = {null};

        CreateFoodDataAccessInterface dataAccess =
                new CreateFoodDataAccessInterface() {
                    @Override
                    public void save(FoodEvent event) {
                        savedEvent[0] = event;
                    }
                };

        // Store the success output.
        final CreateFoodOutputData[] successOutput = {null};

        CreateFoodOutputBoundary presenter =
                new CreateFoodOutputBoundary() {
                    @Override
                    public void prepareSuccessView(
                            CreateFoodOutputData outputData) {
                        successOutput[0] = outputData;
                    }

                    @Override
                    public void prepareFailView(String message) {
                    }
                };

        // Store the event passed to notification.
        final FoodEvent[] notifiedEvent = {null};

        GenerateNotificationInputBoundary notificationInteractor =
                new GenerateNotificationInputBoundary() {
                    @Override
                    public void execute(
                            GenerateNotificationInputData inputData) {
                        notifiedEvent[0] = inputData.getFoodEvent();
                    }
                };

        // Execute the use case.
        CreateFoodInteractor interactor =
                new CreateFoodInteractor(
                        dataAccess,
                        presenter,
                        notificationInteractor
                );

        interactor.execute(inputData);

        // Verify successful creation.
        assertNotNull(savedEvent[0]);
        assertNotNull(successOutput[0]);

        assertEquals("Free Pizza", savedEvent[0].getTitle());
        assertEquals("Free Pizza", successOutput[0].getTitle());
        assertEquals(
                savedEvent[0].getEventId(),
                successOutput[0].getEventId()
        );

        // Verify notification was triggered.
        assertSame(savedEvent[0], notifiedEvent[0]);

      // Verify custom expiration time is preserved.
      assertEquals(
          inputData.getExpiresAt(),
          savedEvent[0].getExpiresAt()
      );
    }

  @Test
  void testDefaultExpirationTime() {
    Building building =
        new Building("001", "Bahen Centre", 43.66, -79.39);

    Location location = new Location(building, "1170");

    CreateFoodInputData inputData = new CreateFoodInputData(
        "Free Pizza",
        "Free pizza at UofT",
        location,
        Set.of(),
        Set.of(),
        false,
        null
    );

    final FoodEvent[] savedEvent = {null};

    CreateFoodDataAccessInterface dataAccess =
        event -> savedEvent[0] = event;

    CreateFoodOutputBoundary presenter =
        new CreateFoodOutputBoundary() {
          @Override
          public void prepareSuccessView(
              CreateFoodOutputData outputData) {
          }

          @Override
          public void prepareFailView(String message) {
            throw new AssertionError(message);
          }
        };

    GenerateNotificationInputBoundary notificationInteractor =
        data -> {};

    CreateFoodInteractor interactor =
        new CreateFoodInteractor(
            dataAccess,
            presenter,
            notificationInteractor
        );

    interactor.execute(inputData);

    assertNotNull(savedEvent[0]);

    assertEquals(
        savedEvent[0].getCreatedAt().plusHours(2),
        savedEvent[0].getExpiresAt()
    );
  }

  @Test
  void testNullTitle() {
    CreateFoodInputData inputData = new CreateFoodInputData(
        null,
        "Free pizza at UofT",
        null,
        Set.of(),
        Set.of(),
        false,
        LocalDateTime.now().plusDays(1)
    );

    final FoodEvent[] savedEvent = {null};

    CreateFoodDataAccessInterface dataAccess =
        event -> savedEvent[0] = event;

    final String[] errorMessage = {null};

    CreateFoodOutputBoundary presenter =
        new CreateFoodOutputBoundary() {
          @Override
          public void prepareSuccessView(
              CreateFoodOutputData outputData) {
          }

          @Override
          public void prepareFailView(String message) {
            errorMessage[0] = message;
          }
        };

    CreateFoodInteractor interactor =
        new CreateFoodInteractor(dataAccess, presenter, null);

    interactor.execute(inputData);

    assertEquals("Title cannot be empty", errorMessage[0]);
    assertNull(savedEvent[0]);
  }

  @Test
  void testNullBuilding() {
    Location location = new Location(null, "1170");

    CreateFoodInputData inputData = new CreateFoodInputData(
        "Free Pizza",
        "Free pizza at UofT",
        location,
        Set.of(),
        Set.of(),
        false,
        LocalDateTime.now().plusDays(1)
    );

    final FoodEvent[] savedEvent = {null};

    CreateFoodDataAccessInterface dataAccess =
        event -> savedEvent[0] = event;

    final String[] errorMessage = {null};

    CreateFoodOutputBoundary presenter =
        new CreateFoodOutputBoundary() {
          @Override
          public void prepareSuccessView(
              CreateFoodOutputData outputData) {
          }

          @Override
          public void prepareFailView(String message) {
            errorMessage[0] = message;
          }
        };

    CreateFoodInteractor interactor =
        new CreateFoodInteractor(dataAccess, presenter, null);

    interactor.execute(inputData);

    assertEquals("Location is required", errorMessage[0]);
    assertNull(savedEvent[0]);
  }
}
