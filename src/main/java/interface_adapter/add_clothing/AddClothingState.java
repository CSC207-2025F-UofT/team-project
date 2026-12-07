package interface_adapter.add_clothing;

/**
 * What the Add Clothing screen is currently showing: an error or a success message.
 */
public class AddClothingState {
  private String error = "";
  private String message = "";

  public String getError() {
    return error;
  }

  public void setError(String error) {
    this.error = error;
  }

  public String getMessage() {
    return message;
  }

  public void setMessage(String message) {
    this.message = message;
  }
}
