package uses.saveOutfitSelection;

import java.util.Map;

public class SaveOutfitSelectionInputData {
  private Map<String, Boolean> addToOutfits;
  private String productID;

  public SaveOutfitSelectionInputData(Map<String, Boolean> addToOutfits, String productID) {
    this.addToOutfits = addToOutfits;
    this.productID = productID;
  }

  public Map<String, Boolean> getAddToOutfits() {
    return addToOutfits;
  }

  public String getProductID() {
    return productID;
  }
}
