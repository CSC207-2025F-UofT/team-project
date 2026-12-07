package use_case.cancel_application;

/**
 * DAO interface for the Cancel Application Use Case.
 */
public interface CancelApplicationDataAccessInterface {
    /**
     * Deletes the application with the given application ID.
     * @param applicationID the applicationID to look for
     */
    void delete(String applicationID, String adopterUsername);
}
