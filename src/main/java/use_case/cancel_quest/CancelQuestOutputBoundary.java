package use_case.cancel_quest;

/** Receives the result of cancelling a quest. */
public interface CancelQuestOutputBoundary {

  /** Shows that the quest was cancelled. */
  void prepareSuccessView(CancelQuestOutputData outputData);

  /** Shows why the quest could not be cancelled. */
  void prepareFailView(String errorMessage);
}
