package use_case.discover_dishes;

/** Specifies the search mode, query and one-based page of recipes to retrieve. */
public class DiscoverDishesInputData {
    // A dish name for a name search, or an ISO alpha-3 country code for a country search.
    private final String searchTarget;
    private final Boolean isSearchByDish;
    private final int page;

    /**
     * Captures a dish-name or country search and the requested page.
     *
     * @param searchTarget dish name or country code, according to search mode
     * @param isSearchByDish true for a dish-name query, false for a country-code query
     * @param page one-based results page number
     */
    public DiscoverDishesInputData(String searchTarget, Boolean isSearchByDish, int page) {
        this.searchTarget = searchTarget;
        this.isSearchByDish = isSearchByDish;
        this.page = page;
    }

    /**
     * Identifies the current dish-name or country query.
     *
     * @return the search target
     */
    public String getSearchTarget() {
        return searchTarget;
    }

    /**
     * Identifies the requested results page.
     *
     * @return the one-based page number
     */
    public int getPage() {
        return page;
    }

    /**
     * Identifies which kind of query the search target contains.
     *
     * @return true for a dish-name query, false for a country query
     */
    public Boolean getSearchByDish() {
        return isSearchByDish;
    }
}
