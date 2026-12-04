package use_case.accept_quest;

/**
 * What the "Do this quest" buttons call. Those buttons live on other people's
 * screens (catalogue, recommendations, map), so they all go through this.
 */
public interface AcceptQuestInputBoundary {
  /** Starts the given quest for the given user; the result goes to the output boundary. */
  void execute(AcceptQuestInputData inputData);
}
