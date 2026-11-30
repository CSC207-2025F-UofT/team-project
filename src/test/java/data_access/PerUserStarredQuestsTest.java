package data_access;

import entity.Location;
import entity.SideQuest;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PerUserStarredQuestsTest {

    private static SideQuest quest(String id, boolean sharedStar) {
        return new SideQuest("Quest " + id, id, "indoor", "free", "under_30_minutes", "not started",
                new Location(43.66, -79.39), List.of("food"), sharedStar, SideQuest.DEFAULT_QUEST);
    }

    @Test
    void usesTheLoggedInUsersStarsInsteadOfTheSharedFlag() {
        Set<String> stars = Set.of("daniel/1");
        String[] user = {"daniel"};
        PerUserStarredQuests source = new PerUserStarredQuests(
                () -> List.of(quest("1", false), quest("2", true)),
                (username, questId) -> stars.contains(username + "/" + questId),
                () -> user[0]);

        List<SideQuest> forDaniel = source.get();
        assertTrue(forDaniel.get(0).isStarred());
        assertFalse(forDaniel.get(1).isStarred());   // shared flag ignored
        assertEquals("Quest 1", forDaniel.get(0).getName());
        assertEquals("1", forDaniel.get(0).getId());
        assertEquals(List.of("food"), forDaniel.get(0).getInterests());

        user[0] = "lucy";
        assertFalse(source.get().get(0).isStarred());
    }
}
