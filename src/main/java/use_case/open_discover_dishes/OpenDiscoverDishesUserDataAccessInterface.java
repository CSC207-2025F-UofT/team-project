package use_case.open_discover_dishes;

import entities.User;

public interface OpenDiscoverDishesUserDataAccessInterface {
    String getCurrentUsername();

    User get(String username);
}
