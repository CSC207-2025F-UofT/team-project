package uses.getOutfitSelection;

import lombok.Getter;

import java.util.Map;

/**
 * The result of a successful run of the get-outfit-selection use case, which lists the user's
 * collections and which of them hold a given product.
 */
@Getter
public class GetOutfitSelectionOutputData {
  private Map<String, Boolean> outfits;
  private String productID;

  public GetOutfitSelectionOutputData(Map<String, Boolean> outfits, String productID) {
    this.productID = productID;
    this.outfits = outfits;
  }

}
