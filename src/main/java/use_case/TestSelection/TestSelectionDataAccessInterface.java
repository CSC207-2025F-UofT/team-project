package use_case.TestSelection;

/**
 * DAO Interface for the Test Selection Use Case.
 */

public interface TestSelectionDataAccessInterface {

    /**
     * Checks if the given username has done a test today already.
     * @param username the username to look for
     * @return true if a user has already done a test today; false otherwise
     */
    boolean hasUserDoneTest(String username);
}
