package uses.addOutfit;

/**
 * Output boundary of the add-outfit use case, which creates a new, empty collection for the user.
 * The presenter implements it.
 */
public interface AddOutfitOutputBoundary {
  void prepareSuccessView();
  void prepareFailView(String failMessage);
}
