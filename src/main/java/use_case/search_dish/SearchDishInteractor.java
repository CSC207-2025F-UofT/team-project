package use_case.search_dish;

import entities.Dish;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import use_case.discover_dishes.ApiAccessBoundary;
import use_case.discover_dishes.ApiException;
import use_case.stamp_dish.CountryListDataAccessInterface;

/**
 * Interactor for the Search Dish use case. Searches TheMealDB by dish name and marks results whose
 * country isn't in our list so the user can pick one.
 */
public class SearchDishInteractor implements SearchDishInputBoundary {
    private final ApiAccessBoundary api;
    private final CountryListDataAccessInterface countryList;
    private final SearchDishOutputBoundary presenter;

    /**
     * Creates the interactor.
     *
     * @param api searches TheMealDB
     * @param countryList the list of valid countries
     * @param presenter receives the search results
     */
    public SearchDishInteractor(
            ApiAccessBoundary api,
            CountryListDataAccessInterface countryList,
            SearchDishOutputBoundary presenter) {
        this.api = api;
        this.countryList = countryList;
        this.presenter = presenter;
    }

    @Override
    public void execute(String query) {
        if (query == null || query.isBlank()) {
            presenter.prepareNoResultsView(query);
            return;
        }
        Dish[] dishes;
        try {
            dishes = api.getDish(query.trim(), true);
        } catch (ApiException e) {
            // API down or bad response: let the user stamp the dish manually instead.
            presenter.prepareApiUnavailableView(
                    "Couldn't reach TheMealDB. Enter the dish manually.");
            return;
        }
        if (dishes.length == 0) {
            presenter.prepareNoResultsView(query);
            return;
        }
        Map<String, String> countryNames = countryList.getCountryNamesByCode();
        List<SearchDishOutputData.Suggestion> suggestions = new ArrayList<>();
        for (Dish dish : dishes) {
            String countryCode;
            String countryName;
            if (countryNames.containsKey(dish.getCountryCode())) {
                countryCode = dish.getCountryCode();
                countryName = countryNames.get(countryCode);
            } else {
                // Country not in our mapping: leave it empty so the view asks the user to pick one.
                countryCode = null;
                countryName = null;
            }
            suggestions.add(
                    new SearchDishOutputData.Suggestion(
                            dish.getId(),
                            dish.getName(),
                            countryCode,
                            countryName,
                            dish.getCategory(),
                            dish.getThumbnailUrl()));
        }
        presenter.prepareSuccessView(new SearchDishOutputData(suggestions));
    }
}
