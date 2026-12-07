package adapters.outfit.getOutfits;

import uses.getOutfits.GetOutfitsInputBoundary;

/**
 * Controller for the get-outfits use case, which lists the user's collections: turns the view's
 * request into input data.
 */
public class GetOutfitsController {
  private final GetOutfitsInputBoundary interactor;

  public GetOutfitsController(GetOutfitsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
