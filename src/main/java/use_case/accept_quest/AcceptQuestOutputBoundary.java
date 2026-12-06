package use_case.accept_quest;

/** Receives the result of accepting a quest. */
public interface AcceptQuestOutputBoundary {

  /** Shows that the quest was accepted. */
  void prepareSuccessView(AcceptQuestOutputData outputData);

  /** Shows why the quest could not be accepted. */
  void prepareFailView(String errorMessage);
}
