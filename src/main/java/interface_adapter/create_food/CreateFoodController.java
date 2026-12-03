package interface_adapter.create_food;

import entity.FoodType;
import entity.Location;
import entity.Subject;
import java.time.LocalDateTime;
import java.util.Set;
import use_case.create_food.CreateFoodInputBoundary;
import use_case.create_food.CreateFoodInputData;

/**
 * Controller for creating a food event.
 */
public class CreateFoodController {

  private final CreateFoodInputBoundary interactor;

  /**
   * Constructs a CreateFoodController.
   *
   * @param interactor the input boundary for creating food events
   */
  public CreateFoodController(CreateFoodInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Handles the request to create a food event.
   *
   * @param title the title of the event
   * @param description the description of the event
   * @param location the location of the event
   * @param foodTypes the types of food available
   * @param relatedSubjects the related subjects
   * @param registrationRequired whether registration is required
   * @param expiresAt the expiration time of the event
   */
  public void execute(String title, String description, Location location,
                        Set<FoodType> foodTypes, Set<Subject> relatedSubjects,
                        boolean registrationRequired, LocalDateTime expiresAt) {

    CreateFoodInputData inputData = new CreateFoodInputData(
                title, description, location, foodTypes,
                relatedSubjects, registrationRequired, expiresAt);

    interactor.execute(inputData);
  }
}