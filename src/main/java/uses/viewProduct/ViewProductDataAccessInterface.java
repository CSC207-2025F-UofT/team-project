package uses.viewProduct;

import entity.Product;

import java.util.Optional;

/** What the view-product use case needs from storage. */
public interface ViewProductDataAccessInterface {
    /**
     * Finds a catalog product by ID.
     *
     * @param productId the product's ID
     * @return the product, or empty if there is none
     */
    Optional<Product> findProductById(String productId);
}
