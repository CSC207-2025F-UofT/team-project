package use_case.add_clothing;

/**
 * How the Add Clothing interactor reports results back to the screen.
 */
public interface AddClothingOutputBoundary {

  /**
   * Shows that the item was saved.
   *
   * @param outputData the saved item's id, name and picture path
   */
  void prepareSuccessView(AddClothingOutputData outputData);

  /**
   * Shows an error; nothing was saved.
   *
   * @param errorMessage what went wrong
   */
  void prepareFailView(String errorMessage);

  /**
   * Goes back to the home screen.
   */
  void switchToWelcomeView();
}
