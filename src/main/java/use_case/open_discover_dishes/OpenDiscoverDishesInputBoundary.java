package use_case.open_discover_dishes;

/** Requests entry to Discover using the current login session. */
public interface OpenDiscoverDishesInputBoundary {
    /** Opens Discover for the active account or requests login when no account is active. */
    void execute();
}
