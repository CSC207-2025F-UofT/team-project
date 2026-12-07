package use_case.star_quest;

/** Which quest was starred or unstarred. */
public class StarQuestOutputData {

  private final String questId;
  private final String questName;
  private final boolean starred;

  /** Creates the result of starring or unstarring a quest. */
  public StarQuestOutputData(String questId, String questName, boolean starred) {
    this.questId = questId;
    this.questName = questName;
    this.starred = starred;
  }

  public String getQuestId() {
    return questId;
  }

  public String getQuestName() {
    return questName;
  }

  public boolean isStarred() {
    return starred;
  }
}
