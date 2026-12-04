package use_case.open_discover_dishes;

public interface OpenDiscoverDishesOutputBoundary {
    void openDiscover(String userId);

    void requireLogin();
}
