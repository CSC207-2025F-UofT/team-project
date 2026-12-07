package adapters.outfit.addOutfit;

import uses.addOutfit.AddOutfitInputBoundary;
import uses.addOutfit.AddOutfitInputData;

public class AddOutfitController {
  private final AddOutfitInputBoundary interactor;

  public AddOutfitController(AddOutfitInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new AddOutfitInputData(outfitName));
  }
}
