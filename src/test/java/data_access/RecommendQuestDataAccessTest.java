
package data_access;

import entity.Location;
import entity.SideQuest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendQuestDataAccessTest {

    private SideQuest quest(String name, String... interests) {
        return new SideQuest(name, "id-" + name, "indoor", "free", "under_10_minutes",
                "Not Started", new Location(43.65, -79.38), List.of(interests),
                false, SideQuest.DEFAULT_QUEST);
    }

    @Test
    void getAllQuestsReturnsWhatTheSourceHas() {
        List<SideQuest> quests = List.of(quest("A"), quest("B"));
        RecommendQuestDataAccess dataAccess = new RecommendQuestDataAccess(() -> quests);

        assertEquals(quests, dataAccess.getAllQuests());
    }

    @Test
    void tagsAreDistinctAndSortedAlphabetically() {
        RecommendQuestDataAccess dataAccess = new RecommendQuestDataAccess(() -> List.of(
                quest("A", "Reading", "Art"),
                quest("B", "Food", "Art"),
                quest("C", "Fitness")));

        assertEquals(List.of("Art", "Fitness", "Food", "Reading"), dataAccess.getAllTags());
    }

    @Test
    void tagsKeepTheirExactSpelling() {
        RecommendQuestDataAccess dataAccess = new RecommendQuestDataAccess(() -> List.of(
                quest("A", "Food"),
                quest("B", "food")));

        // The engine matches interests exactly, so both spellings must stay selectable.
        assertEquals(List.of("Food", "food"), dataAccess.getAllTags());
    }

    @Test
    void noQuestsMeansNoTags() {
        RecommendQuestDataAccess dataAccess = new RecommendQuestDataAccess(List::of);

        assertTrue(dataAccess.getAllTags().isEmpty());
    }

    @Test
    void tagsFollowTheSourceWhenItChanges() {
        List<SideQuest> quests = new java.util.ArrayList<>(List.of(quest("A", "Art")));
        RecommendQuestDataAccess dataAccess = new RecommendQuestDataAccess(() -> quests);
        assertEquals(List.of("Art"), dataAccess.getAllTags());

        quests.add(quest("B", "Music"));

        assertEquals(List.of("Art", "Music"), dataAccess.getAllTags());
    }
}
