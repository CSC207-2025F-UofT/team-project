package uses.viewProduct;

/** Receives the result of opening a product's detail page. */
public interface ViewProductOutputBoundary {
    /**
     * Shows the product's details.
     *
     * @param outputData the details
     */
    void prepareSuccessView(ViewProductOutputData outputData);

    /**
     * Shows that the product could not be loaded.
     *
     * @param errorMessage a message the user can read
     */
    void prepareFailView(String errorMessage);
}
