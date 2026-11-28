package use_case.add_side_quest;

/**
 * The stuff the presenter needs to know about a side quest after it gets saved.
 */
public class AddSideQuestOutputData {
    private final String questId;
    private final String questName;
    private final int exp;

    /**
     * Makes the output data for a newly saved quest.
     *
     * @param questId the id the quest was saved with
     * @param questName the quest's name (its description)
     * @param exp how much XP the quest is worth
     */
    public AddSideQuestOutputData(String questId, String questName, int exp) {
        this.questId = questId;
        this.questName = questName;
        this.exp = exp;
    }

    /**
     * Gets the id of the saved quest.
     *
     * @return the quest id
     */
    public String getQuestId() {
        return questId;
    }

    /**
     * Gets the name of the saved quest.
     *
     * @return the quest name
     */
    public String getQuestName() {
        return questName;
    }

    /**
     * Gets how much XP the quest gives.
     *
     * @return the XP
     */
    public int getExp() {
        return exp;
    }
}
