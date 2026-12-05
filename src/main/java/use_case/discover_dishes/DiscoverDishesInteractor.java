package use_case.discover_dishes;

import entities.Dish;
import use_case.DishData;

/** Selects up to six matching dishes for a requested page and reports the search outcome. */
public class DiscoverDishesInteractor implements DiscoverDishesInputBoundary{
    private final ApiAccessBoundary mealDBObject;
    private final DiscoverDishesOutputBoundary discoverDishesPresenter;

    /**
     * Connects the recipe source to paged result presentation.
     * @param mealDBObject recipe source for country and dish-name searches
     * @param discoverDishesPresenter recipient of search results and errors
     */
    public DiscoverDishesInteractor(ApiAccessBoundary mealDBObject,
                                    DiscoverDishesOutputBoundary discoverDishesPresenter) {
        this.mealDBObject = mealDBObject;
        this.discoverDishesPresenter = discoverDishesPresenter;
    }

    /**
     * Requests the specified page of recipes for a country or dish-name search.
     * @param discoverDishesInputData query, search mode and one-based page number
     */
    public void execute(DiscoverDishesInputData discoverDishesInputData) {
        String searchTarget = discoverDishesInputData.getSearchTarget();
        Boolean isSearchByDish = discoverDishesInputData.getSearchByDish();
        int page = discoverDishesInputData.getPage();
        try {
            Dish[] dishes = mealDBObject.getDish(searchTarget, isSearchByDish);
            int dishStartIndex =  6 * (page - 1); // 6 dishes per page;

            if (dishes.length == 0) {
                discoverDishesPresenter.prepareNoDishFoundView("No Dish Found!");
            }
            else if (dishStartIndex >= dishes.length) {
                int numPages = (dishes.length - 1) / 6 + 1;
                discoverDishesPresenter.prepareOutOfScopeView(
                        "Out of scope! The overall pages are ", numPages);
            }
            else {
                int dishIndex = 0;
                for (int i = dishStartIndex; (i < dishStartIndex + 6) && i < dishes.length; i++) {
                    DiscoverDishesOutputData result = new DiscoverDishesOutputData(
                            new DishData(dishes[i]), dishIndex);
                    discoverDishesPresenter.prepareSuccessView(result);
                    dishIndex++;
                }
            }

        } catch (ApiException e) {
            discoverDishesPresenter.prepareNetworkErrorView(e);
        }
    }
}
