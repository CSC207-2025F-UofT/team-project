package use_case.star_quest;

/** Receives the result of starring or unstarring a quest. */
public interface StarQuestOutputBoundary {

  /** Shows the quest's new starred state. */
  void prepareSuccessView(StarQuestOutputData outputData);

  /** Shows why the quest could not be starred or unstarred. */
  void prepareFailView(String errorMessage);
}
