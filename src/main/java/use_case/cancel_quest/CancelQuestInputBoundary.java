package use_case.cancel_quest;

/** Entry point of the Cancel Quest use case. */
public interface CancelQuestInputBoundary {
  /** Cancels the given quest for the given user; the result goes to the output boundary. */
  void execute(CancelQuestInputData inputData);
}
