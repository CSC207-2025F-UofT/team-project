package uses.getOutfitProducts;

/**
 * Output boundary of the get-outfit-products use case, which lists the products in one collection.
 * The presenter implements it.
 */
public interface GetOutfitProductsOutputBoundary {
  void prepareSuccessView(GetOutfitProductsOutputData output);
}
