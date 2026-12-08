package uses.getOutfitProducts;

/**
 * The request passed to the get-outfit-products use case, which lists the products in one
 * collection.
 */
public class GetOutfitProductsInputData {
  private final String outfitName;

  public GetOutfitProductsInputData(String outfitName) {
    this.outfitName = outfitName;
  }

  public String getOutfitName() {
    return outfitName;
  }
}
