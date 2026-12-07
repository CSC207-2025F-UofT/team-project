package uses.saveUser;

public interface SaveUserOutputBoundary {
    void prepareSuccessView(SaveUserOutputData outputData);

    /**
     * Shows why the user could not be saved.
     *
     * @param errorMessage a message that is safe to show the user
     */
    void prepareFailView(String errorMessage);
}
