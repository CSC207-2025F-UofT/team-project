package uses.saveOutfitSelection;

import java.util.Map;

public class SaveOutfitSelectionInputData {
  private Map<String, Boolean> outfitSelection;
  private String productID;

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
