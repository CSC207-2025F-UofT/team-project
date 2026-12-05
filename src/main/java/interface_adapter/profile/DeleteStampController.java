package interface_adapter.profile;

import use_case.delete_stamp.DeleteStampInputBoundary;
import use_case.delete_stamp.DeleteStampInputData;

/**
 * Controller for the Delete Stamp use case: called when the user confirms deleting a stamp on the
 * Profile.
 */
public class DeleteStampController {

    private final DeleteStampInputBoundary deleteStampInteractor;

    /**
     * Creates the controller for the Delete Stamp use case.
     *
     * @param deleteStampInteractor the Delete Stamp use case
     */
    public DeleteStampController(DeleteStampInputBoundary deleteStampInteractor) {
        this.deleteStampInteractor = deleteStampInteractor;
    }

    /**
     * Deletes one of the user's stamps.
     *
     * @param username the logged-in user's username
     * @param stampId the ID of the stamp to delete
     */
    public void execute(String username, String stampId) {
        deleteStampInteractor.execute(new DeleteStampInputData(username, stampId));
    }
}
