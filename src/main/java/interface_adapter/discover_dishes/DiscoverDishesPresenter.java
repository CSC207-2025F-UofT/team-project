package interface_adapter.discover_dishes;

import use_case.discover_dishes.ApiException;
import use_case.discover_dishes.DiscoverDishesOutputBoundary;
import use_case.discover_dishes.DiscoverDishesOutputData;

public class DiscoverDishesPresenter implements DiscoverDishesOutputBoundary {

    private final DiscoverDishesViewModel discoverDishesViewModel;

    public DiscoverDishesPresenter (DiscoverDishesViewModel discoverDishesViewModel) {
        this.discoverDishesViewModel = discoverDishesViewModel;
    }

    @Override
    public void prepareNoDishFoundView(String info) {
        discoverDishesViewModel.notifyStateChanged(info);

    }

    @Override
    public void prepareOutOfScopeView(String info, int pages) {
        discoverDishesViewModel.notifyStateChanged(info, pages);
    }

    @Override
    public void prepareSuccessView(DiscoverDishesOutputData outputData) {
        discoverDishesViewModel.notifyStateChanged(DishCardMapper.toCard(outputData.getDish()), outputData.getIndexOfDish());
    }

    @Override
    public void prepareNetworkErrorView(ApiException e) {
        discoverDishesViewModel.notifyError("Network error!");
    }
}
