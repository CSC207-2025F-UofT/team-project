package uses.getOutfits;

/**
 * Output boundary of the get-outfits use case, which lists the user's collections. The presenter
 * implements it.
 */
public interface GetOutfitsOutputBoundary {
  void prepareSuccessView(GetOutfitsOutputData output);
}
