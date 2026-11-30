package use_case.star_quest;

import entity.SideQuest;

/** Read-only side quest lookup (Isaac's data). */
public interface StarQuestSideQuestDataAccessInterface {

    /** Returns null if no such quest. */
    SideQuest getSideQuest(String questId);
}
