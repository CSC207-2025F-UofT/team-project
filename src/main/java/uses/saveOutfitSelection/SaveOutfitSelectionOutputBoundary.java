package uses.saveOutfitSelection;

/**
 * Output boundary of the save-outfit-selection use case, which puts a product into the ticked
 * collections and takes it out of the others. The presenter implements it.
 */
public interface SaveOutfitSelectionOutputBoundary {
  void prepareSuccessView();

  /**
   * Shows why the outfits could not be updated.
   *
   * @param failMessage a message that is safe to show the user
   */
  void prepareFailView(String failMessage);
}
