package interface_adapter.discover_dishes;

import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import use_case.open_discover_dishes.OpenDiscoverDishesOutputBoundary;

/** Activates the user's Discover screen or redirects to login. */
public class OpenDiscoverDishesPresenter implements OpenDiscoverDishesOutputBoundary {
    private final DiscoverDishesViewModel discover;
    private final ViewManagerModel navigation;

    /**
     * Connects session initialization with screen navigation.
     *
     * @param discover view model that initializes the Discover session
     * @param navigation model that selects the visible application screen
     */
    public OpenDiscoverDishesPresenter(
            DiscoverDishesViewModel discover, ViewManagerModel navigation) {
        this.discover = discover;
        this.navigation = navigation;
    }

    /**
     * Opens Discover for the authenticated passport owner.
     *
     * @param userId stable ID of the passport owner
     */
    @Override
    public void openDiscover(String userId) {
        discover.openForUser(userId);
        show(DiscoverDishesViewModel.VIEW_NAME);
    }

    /** Directs the user to login before opening Discover. */
    @Override
    public void requireLogin() {
        show(LoginViewModel.VIEW_NAME);
    }

    /**
     * Publishes a navigation change to the view manager.
     *
     * @param viewName registered name of the destination screen
     */
    private void show(String viewName) {
        navigation.setState(viewName);
        navigation.notifyViewChanged();
    }
}
