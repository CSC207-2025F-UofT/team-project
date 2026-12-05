package interface_adapter.discover_dishes;

/** Receives session, result and error events for the Discover screen. */
public interface DiscoverDishesViewModelListener {

    /**
     * Associates the Discover screen with the owner of the active bucket list.
     *
     * @param userId stable ID of the passport owner
     */
    void openForUser(String userId);

    /**
     * Delivers a matching recipe for the indicated result slot.
     *
     * @param dish recipe associated with this operation
     * @param dishIndex zero-based card position within the results page
     */
    void stateChanged(DishCardData dish, int dishIndex);

    /**
     * Reports that the search returned no matching dishes.
     *
     * @param info feedback text from the search use case
     */
    void stateChanged(String info);

    /**
     * Reports the available page count after an out-of-range request.
     *
     * @param info feedback text from the search use case
     * @param pages total number of available results pages
     */
    void stateChanged(String info, int pages);

    /**
     * Displays a dish search error to the user.
     *
     * @param message message describing the failure
     */
    void showError(String message);
}
