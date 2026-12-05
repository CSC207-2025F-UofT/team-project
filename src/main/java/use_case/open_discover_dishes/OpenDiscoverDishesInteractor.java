package use_case.open_discover_dishes;

import entities.User;

public class OpenDiscoverDishesInteractor implements OpenDiscoverDishesInputBoundary {
    private final OpenDiscoverDishesUserDataAccessInterface users;
    private final OpenDiscoverDishesOutputBoundary presenter;

    public OpenDiscoverDishesInteractor(OpenDiscoverDishesUserDataAccessInterface users,
                                        OpenDiscoverDishesOutputBoundary presenter) {
        this.users = users;
        this.presenter = presenter;
    }

    @Override
    public void execute() {
        String username = users.getCurrentUsername();
        User user = username == null ? null : users.get(username);
        if (user == null) {
            presenter.requireLogin();
        } else {
            presenter.openDiscover(user.getUserId());
        }
    }
}
