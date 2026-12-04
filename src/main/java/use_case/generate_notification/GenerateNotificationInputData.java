package use_case.generate_notification;

import entity.FoodEvent;

/**
 * Input data containing the food event used to generate notifications.
 */
public class GenerateNotificationInputData {

  private final FoodEvent foodEvent;

  /**
   * Constructs the input data for generating notifications.
   *
   * @param foodEvent the newly published food event
   */
  public GenerateNotificationInputData(FoodEvent foodEvent) {
    this.foodEvent = foodEvent;
  }

  /**
   * Returns the food event.
   *
   * @return the food event used for notification generation
   */
  public FoodEvent getFoodEvent() {
    return foodEvent;
  }
}