package uses.browse;

/** What kind of browse request produced a set of results. */
public enum SearchKind {
    /** No filters: the whole catalog, in no particular order. */
    ALL,
    /** Only exact filters such as gender or price; every matching product is returned. */
    FILTERED,
    /** Search text or colors: the closest matches first, up to a result limit. */
    SIMILARITY;

    /**
     * Works out the kind of search the filters describe.
     * @param filters validated browse filters
     * @return the search kind
     */
    public static SearchKind of(BrowseFilters filters) {
        if (filters.hasSearchText() || filters.hasColors()) {
            return SIMILARITY;
        }
        if (!filters.getGender().isEmpty()
                || filters.getMinPrice() != null || filters.getMaxPrice() != null) {
            return FILTERED;
        }
        return ALL;
    }
}
