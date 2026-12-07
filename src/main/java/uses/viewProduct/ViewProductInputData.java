package uses.viewProduct;

/** The product the user clicked on. */
public final class ViewProductInputData {
    private final String productId;

    public ViewProductInputData(String productId) {
        this.productId = productId;
    }

    public String getProductId() {
        return productId;
    }
}
