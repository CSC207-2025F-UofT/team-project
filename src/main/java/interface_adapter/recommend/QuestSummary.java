package interface_adapter.recommend;

/**
 * Display-ready version of a SideQuest. Views only ever see this,
 * never the entity itself.
 */
public class QuestSummary {
    private final String name;
    private final String timeText;
    private final String costText;
    private final int exp;

    public QuestSummary(String name, String timeText, String costText, int exp) {
        this.name = name;
        this.timeText = timeText;
        this.costText = costText;
        this.exp = exp;
    }

    public String getName() { return name; }
    public String getTimeText() { return timeText; }
    public String getCostText() { return costText; }
    public int getExp() { return exp; }
}