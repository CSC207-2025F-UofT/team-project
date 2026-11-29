package interface_adapter.accept_quest;

import java.util.function.Supplier;
import use_case.accept_quest.AcceptQuestInputBoundary;
import use_case.accept_quest.AcceptQuestInputData;

/**
 * Receives a "Start Quest" click from any page and runs the Accept Quest use case.
 * The page only knows which quest was clicked; the controller adds who is starting it.
 */
public class AcceptQuestController {
  private final AcceptQuestInputBoundary interactor;
  private final Supplier<String> currentUsername;

  /**
   * Creates the controller.
   *
   * @param interactor the Accept Quest use case
   * @param currentUsername gives the name of the user who is logged in when the button is clicked
   */
  public AcceptQuestController(AcceptQuestInputBoundary interactor,
                               Supplier<String> currentUsername) {
    this.interactor = interactor;
    this.currentUsername = currentUsername;
  }

  /**
   * Starts the given quest for the current user.
   *
   * @param questId the id of the quest whose "Start Quest" button was clicked
   */
  public void execute(String questId) {
    interactor.execute(new AcceptQuestInputData(currentUsername.get(), questId));
  }
}
