package uses.getOutfitSelection;

/**
 * Output boundary of the get-outfit-selection use case, which lists the user's collections and
 * which of them hold a given product. The presenter implements it.
 */
public interface GetOutfitSelectionOutputBoundary {
  void prepareSuccessView(GetOutfitSelectionOutputData output);
}
