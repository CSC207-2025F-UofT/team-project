package uses.saveOutfitSelection;

public interface SaveOutfitSelectionOutputBoundary {
  void prepareSuccessView();

  /**
   * Shows why the outfits could not be updated.
   *
   * @param failMessage a message that is safe to show the user
   */
  void prepareFailView(String failMessage);
}
