package interface_adapter.star_quest;

import use_case.star_quest.StarQuestInputBoundary;
import use_case.star_quest.StarQuestInputData;

import java.util.function.Supplier;

/** Called when the user clicks a quest's heart. */
public class StarQuestController {

    private final StarQuestInputBoundary interactor;
    private final Supplier<String> currentUsername;

    /**
     * Creates the controller.
     *
     * @param interactor      the Star Quest use case
     * @param currentUsername gives the logged-in user's name
     */
    public StarQuestController(StarQuestInputBoundary interactor, Supplier<String> currentUsername) {
        this.interactor = interactor;
        this.currentUsername = currentUsername;
    }

    /**
     * Stars or unstars a quest.
     *
     * @param questId the quest whose heart was clicked
     * @param starred the heart's new state
     */
    public void execute(String questId, boolean starred) {
        interactor.execute(new StarQuestInputData(currentUsername.get(), questId, starred));
    }
}
