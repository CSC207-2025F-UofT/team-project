package use_case.star_quest;

/** Who is starring or unstarring which quest. */
public class StarQuestInputData {

    private final String username;
    private final String questId;
    private final boolean starred;

    /**
     * Creates the input.
     *
     * @param username the logged-in user
     * @param questId  the quest whose heart was clicked
     * @param starred  true to star the quest, false to unstar it
     */
    public StarQuestInputData(String username, String questId, boolean starred) {
        this.username = username;
        this.questId = questId;
        this.starred = starred;
    }

    public String getUsername() {
        return username;
    }

    public String getQuestId() {
        return questId;
    }

    public boolean isStarred() {
        return starred;
    }
}
