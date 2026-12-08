package uses.saveOutfitSelection;

import java.util.Map;

/**
 * The request passed to the save-outfit-selection use case, which puts a product into the ticked
 * collections and takes it out of the others.
 */
public class SaveOutfitSelectionInputData {
  private final Map<String, Boolean> outfitSelection;
  private final String productID;

  public SaveOutfitSelectionInputData(Map<String, Boolean> outfitSelection, String productID) {
    this.outfitSelection = outfitSelection;
    this.productID = productID;
  }

  public Map<String, Boolean> getOutfitSelection() {
    return outfitSelection;
  }

  public String getProductID() {
    return productID;
  }
}
