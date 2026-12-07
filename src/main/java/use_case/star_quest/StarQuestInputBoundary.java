package use_case.star_quest;

/** What a heart button's controller calls. */
public interface StarQuestInputBoundary {
  /** Stars or unstars a quest for a user; the result goes to the output boundary. */
  void execute(StarQuestInputData inputData);
}
