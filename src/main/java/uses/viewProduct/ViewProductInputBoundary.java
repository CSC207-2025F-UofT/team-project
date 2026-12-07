package uses.viewProduct;

/** Opens the detail page of one product. */
public interface ViewProductInputBoundary {
    /**
     * Loads the product's details and passes them to the output boundary.
     *
     * @param inputData which product to show
     */
    void execute(ViewProductInputData inputData);
}
