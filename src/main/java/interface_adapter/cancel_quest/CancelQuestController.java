package interface_adapter.cancel_quest;

import use_case.cancel_quest.CancelQuestInputBoundary;
import use_case.cancel_quest.CancelQuestInputData;

import java.util.function.Supplier;

/** Cancels a quest for the logged-in user. Called by the quest's button on the homepage. */
public class CancelQuestController {

    private final CancelQuestInputBoundary interactor;
    private final Supplier<String> currentUsername;

    /**
     * Creates the controller.
     *
     * @param interactor      the use case
     * @param currentUsername gives the logged-in user's name
     */
    public CancelQuestController(CancelQuestInputBoundary interactor, Supplier<String> currentUsername) {
        this.interactor = interactor;
        this.currentUsername = currentUsername;
    }

    /**
     * Runs the use case for one quest.
     *
     * @param questId the quest the button belongs to
     */
    public void execute(String questId) {
        interactor.execute(new CancelQuestInputData(currentUsername.get(), questId));
    }
}
