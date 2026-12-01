package use_case.MemoryTest;

import java.util.List;

/**
 * The Output Boundary for the Memory Use Case.
 */

public interface MemoryTestOutputBoundary {

    /**
     * Starts the memory test.
     * @param words the list of words user has to memorize
     */
    void prepareMemorizationView(List<String> words);

    /**
     * Updates the memorization timer during the memory test.
     * @param seconds the timer of the memorization round
     */
    void updateTimer(int seconds);

    /**
     * The state in which users input the answers where they memorized, here we will check answers.
     */
    void prepareAnsweringView();

    /**
     * Update view so user can see what answers they input.
     */
    void updateSubmittedAnswers(List<String> submittedAnswers);

    /**
     * User sees their final result.
     */
    void prepareResultsView(MemoryTestOutputData outputData);

    /**
     * Prepares the view for choosing to go back to the Main Menu View
     */
    void prepareChangeToHomeView(String outputData);
}
