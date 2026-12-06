package interface_adapter.profile;

import use_case.open_profile.OpenProfileInputBoundary;
import use_case.open_profile.OpenProfileInputData;

/** The controller for the Open Profile Use Case. */
public class OpenProfileController {

    private final OpenProfileInputBoundary openProfileInteractor;

    /**
     * Creates the controller for the Open Profile use case.
     *
     * @param openProfileInteractor the Open Profile use case
     */
    public OpenProfileController(OpenProfileInputBoundary openProfileInteractor) {
        this.openProfileInteractor = openProfileInteractor;
    }

    /**
     * Opens the Profile screen with the user's latest stats.
     *
     * @param username the logged-in user's username
     */
    public void execute(String username) {
        openProfileInteractor.execute(new OpenProfileInputData(username));
    }
}
