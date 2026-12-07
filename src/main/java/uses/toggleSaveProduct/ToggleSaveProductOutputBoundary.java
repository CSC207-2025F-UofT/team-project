package uses.toggleSaveProduct;

public interface ToggleSaveProductOutputBoundary {
  void prepareSuccessView();    // flip the save button

  /**
   * Shows why the product could not be saved.
   *
   * @param failMessage a message that is safe to show the user
   */
  void prepareFailView(String failMessage);
}
