package use_case.open_discover_dishes;

/** Selects the destination after the current login session has been checked. */
public interface OpenDiscoverDishesOutputBoundary {
    /**
     * Opens Discover for the authenticated passport owner.
     *
     * @param userId stable ID of the passport owner
     */
    void openDiscover(String userId);

    /** Directs the user to login before opening Discover. */
    void requireLogin();
}
