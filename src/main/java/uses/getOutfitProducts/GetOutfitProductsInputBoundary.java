package uses.getOutfitProducts;

/**
 * Input boundary of the get-outfit-products use case, which lists the products in one collection.
 * Controllers call it to run the use case.
 */
public interface GetOutfitProductsInputBoundary {
  void execute(GetOutfitProductsInputData input);
}
