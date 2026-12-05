package interface_adapter.discover_dishes;

import use_case.discover_dishes.ApiException;
import use_case.discover_dishes.DiscoverDishesOutputBoundary;
import use_case.discover_dishes.DiscoverDishesOutputData;

/** Translates dish search outcomes into card updates and messages for the Discover view. */
public class DiscoverDishesPresenter implements DiscoverDishesOutputBoundary {

    private final DiscoverDishesViewModel discoverDishesViewModel;

    /**
     * Connects discovery results and feedback to the Discover view model.
     *
     * @param discoverDishesViewModel model that delivers Discover screen updates
     */
    public DiscoverDishesPresenter(DiscoverDishesViewModel discoverDishesViewModel) {
        this.discoverDishesViewModel = discoverDishesViewModel;
    }

    /**
     * Reports that the search produced no matching dishes.
     *
     * @param info feedback text from the search use case
     */
    @Override
    public void prepareNoDishFoundView(String info) {
        discoverDishesViewModel.notifyStateChanged(info);
    }

    /**
     * Reports that the requested page exceeds the available results.
     *
     * @param info feedback text from the search use case
     * @param pages total number of available results pages
     */
    @Override
    public void prepareOutOfScopeView(String info, int pages) {
        discoverDishesViewModel.notifyStateChanged(info, pages);
    }

    /**
     * Presents a matching recipe in its slot on the current page.
     *
     * @param outputData matching recipe and its position on the page
     */
    @Override
    public void prepareSuccessView(DiscoverDishesOutputData outputData) {
        discoverDishesViewModel.notifyStateChanged(
                DishCardMapper.toCard(outputData.getDish()), outputData.getIndexOfDish());
    }

    /**
     * Reports a failure while retrieving recipes.
     *
     * @param e failure reported by the recipe source
     */
    @Override
    public void prepareNetworkErrorView(ApiException e) {
        discoverDishesViewModel.notifyError("Network error!");
    }
}
