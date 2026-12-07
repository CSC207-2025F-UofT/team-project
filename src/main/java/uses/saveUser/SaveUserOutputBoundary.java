package uses.saveUser;

/**
 * Output boundary of the save use case, which writes the logged-in user's collections to the
 * database. The presenter implements it.
 */
public interface SaveUserOutputBoundary {
    void prepareSuccessView(SaveUserOutputData outputData);

    /**
     * Shows why the user could not be saved.
     *
     * @param errorMessage a message that is safe to show the user
     */
    void prepareFailView(String errorMessage);
}
