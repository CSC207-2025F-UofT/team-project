package adapters.outfitSelection.saveOutfitSelection;

import uses.saveOutfitSelection.SaveOutfitSelectionInputBoundary;
import uses.saveOutfitSelection.SaveOutfitSelectionInputData;

import java.util.Map;

public class SaveOutfitSelectionController {
  private final SaveOutfitSelectionInputBoundary interactor;

  public SaveOutfitSelectionController(SaveOutfitSelectionInputBoundary interactor) {
    this.interactor = interactor;
  }

  public void execute(Map<String, Boolean> outfitSelection, String productID) {
    interactor.execute(new SaveOutfitSelectionInputData(outfitSelection, productID));
  }
}
