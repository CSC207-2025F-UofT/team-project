package uses.saveOutfitSelection;

import entity.Product;

import java.util.Optional;

/** What the save-outfit-selection use case needs from storage. */
public interface SaveOutfitSelectionDataAccessInterface {
  /**
   * Finds a catalog product by ID.
   *
   * @param productID the product's ID
   * @return the product, or empty if there is none
   */
  Optional<Product> findProductById(String productID);
}
