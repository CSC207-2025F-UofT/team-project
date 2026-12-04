package interface_adapter.create_food;

/**
 * View model for creating a food event.
 */
public class CreateFoodViewModel {

  private String message = "";
  private String eventId = "";
  private boolean success;

  /**
   * Returns the message to be displayed.
   *
   * @return the message
   */
  public String getMessage() {
    return message;
  }

  /**
   * Updates the message to be displayed.
   *
   * @param message the new message to display
   */
  public void setMessage(String message) {
    this.message = message;
  }

  /**
   * Returns the current event ID.
   *
   * @return the current event ID
   */
  public String getEventId() {
    return eventId;
  }

  /**
   * Updates the food event ID.
   *
   * @param eventId the new event ID
   */
  public void setEventId(String eventId) {
    this.eventId = eventId;
  }

  /**
   * Returns the result to indicate whether the event was created successfully.
   *
   * @return true if the event was created successfully, false otherwise
   */
  public boolean isSuccess() {
    return success;
  }

  /**
   * Updates the result to indicate whether the event was created successfully.
   *
   * @param success whether the event was created successfully
   */
  public void setSuccess(boolean success) {
    this.success = success;
  }
}

