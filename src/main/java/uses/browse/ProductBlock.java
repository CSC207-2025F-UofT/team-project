package uses.browse;

import entity.Product;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ProductBlock {
    @Getter
    private final List<Product> products;
    private final boolean hasMore;

    public ProductBlock(List<Product> products, boolean hasMore) {
        this.products = Collections.unmodifiableList(new ArrayList<>(products));
        this.hasMore = hasMore;
    }

    public boolean hasMore() {
        return hasMore;
    }
}
