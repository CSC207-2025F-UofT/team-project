package interface_adapter.view_profile;

import use_case.view_profile.ViewProfileInputBoundary;

/** Asks the View Profile use case to load the logged in user's profile. */
public class ViewProfileController {
    private final ViewProfileInputBoundary interactor;

    public ViewProfileController(ViewProfileInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}