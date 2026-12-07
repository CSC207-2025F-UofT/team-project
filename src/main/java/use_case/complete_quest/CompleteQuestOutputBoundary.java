package use_case.complete_quest;

/**
 * What the interactor calls when it's done. The presenter implements this.
 * The interactor never knows about Swing or the view.
 */
public interface CompleteQuestOutputBoundary {

  /** Shows the EXP gained and any level up after completing a quest. */
  void prepareSuccessView(CompleteQuestOutputData outputData);

  /** Shows why the quest could not be completed. */
  void prepareFailView(String errorMessage);

  /** Asks the UI to offer a journal entry for this quest (Pauline's use case). */
  void promptJournal(String questId);
}
