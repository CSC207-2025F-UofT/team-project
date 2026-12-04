package interface_adapter.discover_dishes;

public interface DiscoverDishesViewModelListener {

    void openForUser(String userId);
    void stateChanged(DishCardData dish, int dishIndex);
    void stateChanged(String info);
    void stateChanged(String info, int pages);
    void showError(String message);
}
