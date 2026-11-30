package use_case.star_quest;

/** Storage for each user's starred quests (Daniel's data). */
public interface StarQuestDataAccessInterface {

    /**
     * Stars or unstars a quest for one user. Starring twice is the same as once.
     *
     * @param username the user
     * @param questId  the quest
     * @param starred  true to star, false to unstar
     */
    void setStarred(String username, String questId, boolean starred);
}
