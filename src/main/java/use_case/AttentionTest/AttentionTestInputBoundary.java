package use_case.AttentionTest;

public interface AttentionTestInputBoundary {

    /**
     * Executes the Attention Test use case.
     * @param inputData the input data
     */
    void execute(AttentionTestInputData inputData);

    /**
     * Starts a new round of the Attention Test.
     */
    void nextRound();

    /**
     * Handles User input when click on a slot in the view.
     */
    void handleUserClick(int slot);

    /**
     * Handles User visibility of the targets seen on screen for each round during the Attention Test.
     */
    void hideTargets();

    /**
     * Executes change of view from Attention Test to Main Menu.
     * @param CognitiveDataInput the input data
     */
    void executeReturnHome(AttentionTestInputData CognitiveDataInput);
}
