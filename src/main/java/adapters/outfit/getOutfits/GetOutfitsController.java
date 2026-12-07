package adapters.outfit.getOutfits;

import uses.getOutfits.GetOutfitsInputBoundary;

public class GetOutfitsController {
  private final GetOutfitsInputBoundary interactor;

  public GetOutfitsController(GetOutfitsInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute() {
    interactor.execute();
  }
}
