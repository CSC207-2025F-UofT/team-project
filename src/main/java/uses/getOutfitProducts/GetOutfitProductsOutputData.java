package uses.getOutfitProducts;

import java.util.Set;

public class GetOutfitProductsOutputData {
  private Set<String> productIDs;

  public GetOutfitProductsOutputData(Set<String> productIDs) {
    this.productIDs = productIDs;
  }

  public Set<String> getProductIDs() {
    return productIDs;
  }
}
