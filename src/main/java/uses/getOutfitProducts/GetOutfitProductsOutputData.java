package uses.getOutfitProducts;

import lombok.Getter;

import java.util.Set;

@Getter
public class GetOutfitProductsOutputData {
  private Set<String> productIDs;
  private String selectedOutfitName;

  public GetOutfitProductsOutputData(Set<String> productIDs, String selectedOutfitName) {
    this.selectedOutfitName = selectedOutfitName;
    this.productIDs = productIDs;
  }
}
