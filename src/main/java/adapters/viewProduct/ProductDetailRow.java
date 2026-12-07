package adapters.viewProduct;

/** One labelled line of a product's details, such as "Brand" and "Acme". */
public final class ProductDetailRow {
    private final String label;
    private final String value;

    public ProductDetailRow(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getLabel() {
        return label;
    }

    /** The value; may hold several lines, separated by {@code \n}. */
    public String getValue() {
        return value;
    }
}
