package uses.browse;

import entity.Product;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ProductBlock {
    private final List<Product> products;
    private final boolean hasMore;

    public ProductBlock(List<Product> products, boolean hasMore) {
        this.products = Collections.unmodifiableList(new ArrayList<>(products));
        this.hasMore = hasMore;
    }

    public List<Product> getProducts() {
        return products;
    }

    public boolean hasMore() {
        return hasMore;
    }
}
