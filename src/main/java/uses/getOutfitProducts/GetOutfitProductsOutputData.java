package uses.getOutfitProducts;

import uses.browse.ProductSummary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The products in one outfit, in the order they were added. */
public final class GetOutfitProductsOutputData {
  private final List<ProductSummary> products;
  private final String selectedOutfitName;

  public GetOutfitProductsOutputData(List<ProductSummary> products, String selectedOutfitName) {
    this.products = Collections.unmodifiableList(new ArrayList<>(products));
    this.selectedOutfitName = selectedOutfitName;
  }

  /**
   * Returns the outfit's products, in the order they were added.
   *
   * @return an unmodifiable list of product summaries
   */
  public List<ProductSummary> getProducts() {
    return products;
  }

  /**
   * Returns the IDs of the outfit's products.
   *
   * @return a new set of product IDs; changing it has no effect
   */
  public Set<String> getProductIDs() {
    Set<String> ids = new HashSet<>();
    for (ProductSummary product : products) {
      ids.add(product.getId());
    }
    return ids;
  }

  public String getSelectedOutfitName() {
    return selectedOutfitName;
  }
}
