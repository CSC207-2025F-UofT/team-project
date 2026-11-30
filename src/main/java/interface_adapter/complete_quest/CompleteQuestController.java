package interface_adapter.complete_quest;

import use_case.complete_quest.CompleteQuestInputBoundary;
import use_case.complete_quest.CompleteQuestInputData;

import java.util.function.Supplier;

/** Completes a quest for the logged-in user. Called by the quest's button on the homepage. */
public class CompleteQuestController {

    private final CompleteQuestInputBoundary interactor;
    private final Supplier<String> currentUsername;

    /**
     * Creates the controller.
     *
     * @param interactor      the use case
     * @param currentUsername gives the logged-in user's name
     */
    public CompleteQuestController(CompleteQuestInputBoundary interactor, Supplier<String> currentUsername) {
        this.interactor = interactor;
        this.currentUsername = currentUsername;
    }

    /**
     * Runs the use case for one quest.
     *
     * @param questId the quest the button belongs to
     */
    public void execute(String questId) {
        interactor.execute(new CompleteQuestInputData(currentUsername.get(), questId));
    }
}
