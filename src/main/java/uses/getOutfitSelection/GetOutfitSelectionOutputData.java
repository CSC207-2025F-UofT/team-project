package uses.getOutfitSelection;

import lombok.Getter;

import java.util.Map;

@Getter
public class GetOutfitSelectionOutputData {
  private Map<String, Boolean> outfits;
  private String productID;

  public GetOutfitSelectionOutputData(Map<String, Boolean> outfits, String productID) {
    this.productID = productID;
    this.outfits = outfits;
  }

}
