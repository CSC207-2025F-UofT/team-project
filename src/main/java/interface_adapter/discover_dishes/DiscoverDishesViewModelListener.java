package interface_adapter.discover_dishes;

import use_case.discover_dishes.ApiException;

public interface DiscoverDishesViewModelListener {

    void stateChanged(String dishName, String countryCode, int dishIndex, String dishInstruction);
    void stateChanged(String dishName, String countryCode, String imageUrl, int dishIndex, String dishInstruction);
    void stateChanged(String info);
    void stateChanged(String info, int pages);
    void stateChanged(ApiException e);
}
