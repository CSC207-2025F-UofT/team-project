package use_case.discover_dishes;

/** Accepts requests to search recipes and present one page of matches. */
public interface DiscoverDishesInputBoundary {

    /**
     * Requests the specified page of recipes for a country or dish-name search.
     *
     * @param discoverDishesInputData query, search mode and one-based page number
     */
    void execute(DiscoverDishesInputData discoverDishesInputData);
}
