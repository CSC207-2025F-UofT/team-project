package use_case.TestSelection;

/**
 * Input Boundary for the Test Selection Use Case.
 */

public interface TestSelectionInputBoundary {
    /**
     * Executes the Test Selection use case.
     * @param CognitiveDataInput the input data
     */
    void execute(TestSelectionInputData CognitiveDataInput);

    /**
     * Executes change of view from Test Selection to Main Menu.
     * @param CognitiveDataInput the input data
     */
    void executeReturnHome(TestSelectionInputData CognitiveDataInput);
}
