package use_case.discover_dishes;

import entities.Dish;

/** Supplies recipes for a dish-name or country search. */
public interface ApiAccessBoundary {
    /**
     * Searches for recipes by dish name or country code.
     *
     * @param target dish name or country code, according to search mode
     * @param isSearchByDish true for a dish-name query, false for a country-code query
     * @return matching recipes, or an empty array for no matches
     * @throws ApiException if the recipe service fails or returns invalid data
     */
    Dish[] getDish(String target, Boolean isSearchByDish);
}
