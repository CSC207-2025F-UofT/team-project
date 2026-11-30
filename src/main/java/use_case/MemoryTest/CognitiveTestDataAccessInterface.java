package use_case.MemoryTest;

/**
 * DAO Interface for the Memory and Attention Use Case; handles saving user score in external API.
 */

public interface CognitiveTestDataAccessInterface {

    /**
     * Saves the user's test attempt.
     * @param username the username to look for
     * @param doneTest the user has done a test for the day
     * @param testType the type of test the user has done
     * @param score the score the user has received from the test
     */
    void saveUserAttemptTest(String username, boolean doneTest, String testType, double score) ;
}
