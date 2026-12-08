package uses.getOutfitSelection;

/**
 * The request passed to the get-outfit-selection use case, which lists the user's collections and
 * which of them hold a given product.
 */
public class GetOutfitSelectionInputData {
  private final String productID;

  public GetOutfitSelectionInputData(String productID) {
    this.productID = productID;
  }

  public String getProductID() {
    return productID;
  }
}
