package use_case.MemoryTest;

/**
 * Input Boundary for the Memory Use Case.
 */

public interface MemoryTestInputBoundary {

    /**
     * Executes the Memory Test use case.
     * @param CognitiveDataInput the input data
     */
    void userStartsMemorizationTest(MemoryTestInputData CognitiveDataInput);

    /**
     * Executes the next stage of the Memory Test use case, allowing user to input their answers that they memorized.
     * @param answer the answer of the user
     */
    void userSubmitsAnswers(String answer);

    /**
     * Executes the last stage of the Memory Test use case. User has finished the Memory Test.
     */
    void userFinishesTest();

    /**
     * Executes change of view from Memory Test to Main Menu.
     * @param CognitiveDataInput the input data
     */
    void executeReturnHome(MemoryTestInputData CognitiveDataInput);
}
