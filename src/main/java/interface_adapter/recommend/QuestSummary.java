package interface_adapter.recommend;

/**
 * Display-ready version of a SideQuest. Views only ever see this,
 * never the entity itself.
 */
public class QuestSummary {
  private final String id;
  private final String name;
  private final String timeText;
  private final String costText;
  private final int exp;

  /** Creates the display text for one recommended quest. */
  public QuestSummary(String id, String name, String timeText, String costText,
                        int exp) {
    this.id = id;
    this.name = name;
    this.timeText = timeText;
    this.costText = costText;
    this.exp = exp;
  }

  /** Identifies the quest, so "View Quest" and the heart know which quest they act on. */
  public String getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public String getTimeText() {
    return timeText;
  }

  public String getCostText() {
    return costText;
  }

  public int getExp() {
    return exp;
  }
}