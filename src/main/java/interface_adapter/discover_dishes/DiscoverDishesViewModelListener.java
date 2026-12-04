package interface_adapter.discover_dishes;

import use_case.DishData;
import use_case.discover_dishes.ApiException;

public interface DiscoverDishesViewModelListener {

    void openForUser(String userId);
    void stateChanged(DishData dish, int dishIndex);
    void stateChanged(String info);
    void stateChanged(String info, int pages);
    void stateChanged(ApiException e);
}
