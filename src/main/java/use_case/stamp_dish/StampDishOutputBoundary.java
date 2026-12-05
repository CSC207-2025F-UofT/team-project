package use_case.stamp_dish;

/**
 * How the Stamp Dish use case reports its result to the presenter.
 */
public interface StampDishOutputBoundary {
    /**
     * Shows that the stamp was saved.
     *
     * @param outputData the saved dish and the passport's new totals
     */
    void prepareSuccessView(StampDishOutputData outputData);

    /**
     * Shows why the stamp could not be saved.
     *
     * @param errorMessage the message to show the user
     */
    void prepareFailView(String errorMessage);
}