package use_case.support;

import entity.Location;
import entity.SideQuest;
import use_case.accept_quest.AcceptQuestSideQuestDataAccessInterface;
import use_case.complete_quest.CompleteQuestSideQuestDataAccessInterface;
import use_case.view_dashboard.ViewDashboardSideQuestDataAccessInterface;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test stand-in for Isaac's side quest storage. Lives in the test folder
 * only, so it never competes with his real DAO.
 */
public class FakeSideQuestDataAccess implements
        AcceptQuestSideQuestDataAccessInterface,
        CompleteQuestSideQuestDataAccessInterface,
        ViewDashboardSideQuestDataAccessInterface {

    private final Map<String, SideQuest> quests = new HashMap<>();

    @Override
    public SideQuest getSideQuest(String questId) {
        return quests.get(questId);
    }

    public void add(String questId, SideQuest quest) {
        quests.put(questId, quest);
    }

    /**
     * A valid side quest with the given name and EXP. SideQuest works out EXP
     * from the expected time, so only 20, 40, 60 and 100 are possible.
     */
    public static SideQuest quest(String name, int exp) {
        return new SideQuest(name, name, "indoor", "free", expectedTimeFor(exp), "not started",
                new Location(43.66, -79.39), List.of("food"), false, SideQuest.DEFAULT_QUEST);
    }

    private static String expectedTimeFor(int exp) {
        switch (exp) {
            case 20:
                return "under_10_minutes";
            case 40:
                return "under_30_minutes";
            case 60:
                return "under_60_minutes";
            case 100:
                return "over_60_minutes";
            default:
                throw new IllegalArgumentException("SideQuest EXP must be 20, 40, 60 or 100");
        }
    }
}
