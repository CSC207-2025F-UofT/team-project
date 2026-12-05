package use_case.delete_stamp;

/**
 * Input data for the Delete Stamp use case: whose stamp, and which one.
 */
public class DeleteStampInputData {

    private final String username;
    private final String stampId;

    /**
     * Creates the input for deleting a stamp.
     *
     * @param username the logged-in user's username
     * @param stampId the ID of the stamp to delete
     */
    public DeleteStampInputData(String username, String stampId) {
        this.username = username;
        this.stampId = stampId;
    }

    public String getUsername() {
        return username;
    }

    public String getStampId() {
        return stampId;
    }
}
