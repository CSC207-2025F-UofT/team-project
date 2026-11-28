package use_case.add_side_quest;

/**
 * What the interactor calls once it's done, so the presenter can update the screen.
 */
public interface AddSideQuestOutputBoundary {

    /**
     * Called when the side quest got saved properly.
     *
     * @param outputData info about the quest that was just saved
     */
    void prepareSuccessView(AddSideQuestOutputData outputData);

    /**
     * Called when the quest couldn't be saved, like if a field was left empty or was invalid.
     *
     * @param error the message to show the user
     */
    void prepareFailView(String error);
}
