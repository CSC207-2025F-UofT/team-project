package use_case.add_side_quest;

/** Entry point of the Add Side Quest use case. */
public interface AddSideQuestInputBoundary {
  /** Checks the new quest and saves it; the result goes to the output boundary. */
  void execute(AddSideQuestInputData inputData);
}

