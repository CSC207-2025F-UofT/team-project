package data.user;

import entity.Product;

import java.util.Collection;
import java.util.List;

/**
 * Finds catalog products by ID. {@link CosmosUserDataBase} stores only product IDs in each
 * user document and uses this to turn them back into {@link Product}s when a user is loaded.
 */
public interface ProductLookup {
    /**
     * Finds the products with the given IDs. IDs with no matching product are skipped.
     *
     * @param productIds the IDs to look up; may be empty
     * @return the products found, in no particular order; never null
     */
    List<Product> findProductsByIds(Collection<String> productIds);
}
