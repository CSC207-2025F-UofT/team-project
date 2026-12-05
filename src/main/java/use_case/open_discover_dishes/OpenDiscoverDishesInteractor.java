package use_case.open_discover_dishes;

import entities.User;

/** Resolves the signed-in user before requesting navigation to Discover. */
public class OpenDiscoverDishesInteractor implements OpenDiscoverDishesInputBoundary {
    private final OpenDiscoverDishesUserDataAccessInterface users;
    private final OpenDiscoverDishesOutputBoundary presenter;

    /**
     * Connects the current session lookup to the Discover navigation decision.
     * @param users lookup for the current session and its account
     * @param presenter recipient of the use case's outcome
     */
    public OpenDiscoverDishesInteractor(OpenDiscoverDishesUserDataAccessInterface users,
                                        OpenDiscoverDishesOutputBoundary presenter) {
        this.users = users;
        this.presenter = presenter;
    }

    /** Opens Discover for the active account or requests login when no account is active. */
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
