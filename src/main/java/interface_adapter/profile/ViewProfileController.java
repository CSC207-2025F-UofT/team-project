package interface_adapter.profile;

import use_case.view_profile.ViewProfileInputBoundary;
import use_case.view_profile.ViewProfileInputData;

/**
 * The controller for the View Profile Use Case.
 */
public class ViewProfileController {

    private final ViewProfileInputBoundary viewProfileInteractor;

    /**
     * Creates the controller for the View Profile use case.
     *
     * @param viewProfileInteractor the View Profile use case
     */
    public ViewProfileController(ViewProfileInputBoundary viewProfileInteractor) {
        this.viewProfileInteractor = viewProfileInteractor;
    }

    /**
     * Opens the Profile screen with the user's latest stats.
     *
     * @param username the logged-in user's username
     */
    public void execute(String username) {
        viewProfileInteractor.execute(new ViewProfileInputData(username));
    }
}