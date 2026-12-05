package interface_adapter.discover_dishes;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.open_discover_dishes.OpenDiscoverDishesOutputBoundary;

public class OpenDiscoverDishesPresenter implements OpenDiscoverDishesOutputBoundary {
    private final DiscoverDishesViewModel discover;
    private final ViewManagerModel navigation;

    public OpenDiscoverDishesPresenter(DiscoverDishesViewModel discover, ViewManagerModel navigation) {
        this.discover = discover;
        this.navigation = navigation;
    }

    @Override
    public void openDiscover(String userId) {
        discover.openForUser(userId);
        show(DiscoverDishesViewModel.VIEW_NAME);
    }

    @Override
    public void requireLogin() {
        show(LoginViewModel.VIEW_NAME);
    }

    private void show(String viewName) {
        navigation.setState(viewName);
        navigation.notifyViewChanged();
    }
}
