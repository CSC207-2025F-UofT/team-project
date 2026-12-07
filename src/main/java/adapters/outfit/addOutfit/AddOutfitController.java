package adapters.outfit.addOutfit;

import uses.addOutfit.AddOutfitInputBoundary;
import uses.addOutfit.AddOutfitInputData;

/**
 * Controller for the add-outfit use case, which creates a new, empty collection for the user: turns
 * the view's request into input data.
 */
public class AddOutfitController {
  private final AddOutfitInputBoundary interactor;

  public AddOutfitController(AddOutfitInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(String outfitName) {
    interactor.execute(new AddOutfitInputData(outfitName));
  }
}
