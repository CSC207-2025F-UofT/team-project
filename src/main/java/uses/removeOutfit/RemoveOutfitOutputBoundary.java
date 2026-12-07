package uses.removeOutfit;

/**
 * Output boundary of the remove-outfit use case, which deletes one of the user's collections. The
 * presenter implements it.
 */
public interface RemoveOutfitOutputBoundary {
  void prepareSuccessView();
  void prepareFailView(String failMessage);
}
