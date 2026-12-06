package uses.toggleSaveProduct;

import entity.Product;

import java.util.Optional;

/** What the toggle-save-product use case needs from storage. */
public interface ToggleSaveProductDataAccessInterface {
  /**
   * Finds a catalog product by ID.
   *
   * @param productID the product's ID
   * @return the product, or empty if there is none
   */
  Optional<Product> findProductById(String productID);
}
