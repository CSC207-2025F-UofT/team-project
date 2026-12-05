package interface_adapter.discover_dishes;

import use_case.discover_dishes.DiscoverDishesInputBoundary;
import use_case.discover_dishes.DiscoverDishesInputData;

/** Translates the search controls into a paged dish search request. */
public class DiscoverDishesController {

    private final DiscoverDishesInputBoundary discoverDishesInteractor;

    /**
     * Connects search requests from the view to the discovery input boundary.
     *
     * @param discoverDishesInteractor input boundary for dish searches
     */
    public DiscoverDishesController(DiscoverDishesInputBoundary discoverDishesInteractor) {
        this.discoverDishesInteractor = discoverDishesInteractor;
    }

    /**
     * Requests the specified page of recipes for a country or dish-name search.
     *
     * @param searchTarget dish name or country code, according to search mode
     * @param isSearchByDish true for a dish-name query, false for a country-code query
     * @param page one-based results page number
     */
    public void execute(String searchTarget, Boolean isSearchByDish, int page) {
        final DiscoverDishesInputData discoverDishesInputData =
                new DiscoverDishesInputData(searchTarget, isSearchByDish, page);
        discoverDishesInteractor.execute(discoverDishesInputData);
    }
}
