
package use_case.recommend;

import entity.Location;
import entity.SideQuest;
import entity.UserPreferences;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests the engine directly, covering edge cases the interactor tests don't reach. */
class RecommendationEngineTest {

    private RecommendationEngine engine;

    @BeforeEach
    void setUp() {
        engine = new RecommendationEngine();
    }

    private SideQuest quest(String name, String isIndoor, String expectedTime,
                            String budget, String... interests) {
        return new SideQuest(name, "id-" + name, isIndoor, budget, expectedTime,
                "Not Started", new Location(43.65, -79.38), List.of(interests),
                false, SideQuest.DEFAULT_QUEST);
    }

    private UserPreferences prefs(List<String> interests, String activity,
                                  String time, String budget) {
        UserPreferences prefs = new UserPreferences();
        prefs.setInterests(interests);
        prefs.setActivityType(activity);
        prefs.setAvailableTime(time);
        prefs.setBudget(budget);
        return prefs;
    }

    private UserPreferences anything() {
        return prefs(List.of(), "either", "over_60_minutes", "over_fifty");
    }

    private List<String> names(List<SideQuest> quests) {
        List<String> names = new ArrayList<>();
        for (SideQuest quest : quests) {
            names.add(quest.getName());
        }
        return names;
    }

    @Test
    void emptyQuestListGivesEmptyResult() {
        assertTrue(engine.recommend(List.of(), anything()).isEmpty());
    }

    @Test
    void questWithAnUnknownBudgetNeverFits() {
        List<SideQuest> all = List.of(quest("Odd", "indoor", "under_10_minutes", "mystery_budget"));

        assertTrue(engine.recommend(all, anything()).isEmpty());
    }

    @Test
    void anUnknownBudgetLimitMatchesNothing() {
        List<SideQuest> all = List.of(quest("A", "indoor", "under_10_minutes", "free"));

        assertTrue(engine.recommend(all,
                prefs(List.of(), "either", "over_60_minutes", "mystery_budget")).isEmpty());
    }

    @Test
    void anUnknownTimeLimitMatchesNothing() {
        List<SideQuest> all = List.of(quest("A", "indoor", "under_10_minutes", "free"));

        assertTrue(engine.recommend(all,
                prefs(List.of(), "either", "someday", "over_fifty")).isEmpty());
    }

    @Test
    void questsWithTheSameScoreAreAllKept() {
        List<SideQuest> all = List.of(
                quest("A", "indoor", "under_10_minutes", "free", "coffee"),
                quest("B", "indoor", "under_10_minutes", "free", "coffee"),
                quest("C", "indoor", "under_10_minutes", "free", "coffee"));

        List<SideQuest> result = engine.recommend(all,
                prefs(List.of("coffee"), "indoor", "over_60_minutes", "over_fifty"));

        Set<String> expected = new HashSet<>(List.of("A", "B", "C"));
        assertEquals(expected, new HashSet<>(names(result)));
    }

    @Test
    void aQuestForEitherSettingMatchesAnyPreferredActivity() {
        List<SideQuest> all = List.of(
                quest("Outdoor", "outdoor", "under_10_minutes", "free"),
                quest("Either", "either", "under_10_minutes", "free"));

        List<SideQuest> result = engine.recommend(all,
                prefs(List.of(), "indoor", "over_60_minutes", "over_fifty"));

        assertEquals(List.of("Either", "Outdoor"), names(result));
    }

    @Test
    void choosingEitherKeepsBothIndoorAndOutdoorQuests() {
        List<SideQuest> all = List.of(
                quest("Indoor", "indoor", "under_10_minutes", "free"),
                quest("Outdoor", "outdoor", "under_10_minutes", "free"));

        assertEquals(2, engine.recommend(all, anything()).size());
    }

    @Test
    void interestsAreMatchedExactlyIncludingCase() {
        List<SideQuest> all = List.of(
                quest("Capitalised", "indoor", "under_10_minutes", "free", "Coffee"),
                quest("Lowercase", "indoor", "under_10_minutes", "free", "coffee"));

        List<SideQuest> result = engine.recommend(all,
                prefs(List.of("coffee"), "indoor", "over_60_minutes", "over_fifty"));

        assertEquals(List.of("Lowercase", "Capitalised"), names(result));
    }

    @Test
    void theInputListIsNotModified() {
        List<SideQuest> all = new ArrayList<>(List.of(
                quest("A", "indoor", "under_10_minutes", "free", "art"),
                quest("B", "indoor", "under_10_minutes", "free", "coffee"),
                quest("C", "indoor", "over_60_minutes", "free")));
        List<SideQuest> before = new ArrayList<>(all);

        engine.recommend(all, prefs(List.of("coffee"), "indoor", "under_30_minutes", "free"));

        assertEquals(before, all);
    }
}