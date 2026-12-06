package entity;

import java.util.ArrayList;
import java.util.List;

/** Builds minimal {@link Product}s for tests: only the ID is set. */
public final class TestProducts {
    private TestProducts() {
    }

    /**
     * Makes a product with the given ID.
     *
     * @param id the product ID
     * @return the product
     */
    public static Product product(String id) {
        return Product.builder().id(id).build();
    }

    /**
     * Makes one product per given ID, in order.
     *
     * @param ids the product IDs
     * @return the products
     */
    public static List<Product> products(String... ids) {
        List<Product> result = new ArrayList<>();
        for (String id : ids) {
            result.add(product(id));
        }
        return result;
    }
}
