
package entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserPreferencesTest {

    private UserPreferences prefs;

    @BeforeEach
    void setUp() {
        prefs = new UserPreferences();
    }

    private static List<String> interests(int count) {
        List<String> result = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            result.add("interest-" + i);
        }
        return result;
    }

    @Test
    void newPreferencesStartEmpty() {
        assertTrue(prefs.getInterests().isEmpty());
        assertNull(prefs.getActivityType());
        assertNull(prefs.getAvailableTime());
        assertNull(prefs.getBudget());
    }

    @Test
    void settersStoreTheValues() {
        prefs.setActivityType("outdoor");
        prefs.setAvailableTime("under_30_minutes");
        prefs.setBudget("free");
        prefs.setInterests(List.of("coffee", "hiking"));

        assertEquals("outdoor", prefs.getActivityType());
        assertEquals("under_30_minutes", prefs.getAvailableTime());
        assertEquals("free", prefs.getBudget());
        assertEquals(List.of("coffee", "hiking"), prefs.getInterests());
    }

    @Test
    void exactlyTheMaximumNumberOfInterestsIsAccepted() {
        prefs.setInterests(interests(UserPreferences.MAX_INTERESTS));

        assertEquals(UserPreferences.MAX_INTERESTS, prefs.getInterests().size());
    }

    @Test
    void oneInterestOverTheMaximumIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> prefs.setInterests(interests(UserPreferences.MAX_INTERESTS + 1)));
    }

    @Test
    void rejectedInterestsLeaveThePreviousOnesUntouched() {
        prefs.setInterests(List.of("coffee", "hiking"));

        assertThrows(IllegalArgumentException.class,
                () -> prefs.setInterests(interests(UserPreferences.MAX_INTERESTS + 1)));

        assertEquals(List.of("coffee", "hiking"), prefs.getInterests());
    }

    @Test
    void setInterestsCopiesTheList() {
        List<String> original = new ArrayList<>(List.of("coffee"));
        prefs.setInterests(original);

        original.add("hiking");

        assertEquals(List.of("coffee"), prefs.getInterests());
    }

    @Test
    void returnedInterestsCannotBeModified() {
        prefs.setInterests(List.of("coffee"));

        assertThrows(UnsupportedOperationException.class, () -> prefs.getInterests().add("hiking"));
    }

    @Test
    void optionListsAreOrderedFromSmallestToLargest() {
        // RecommendationEngine compares time and budget by position in these lists.
        assertEquals(List.of("under_10_minutes", "under_30_minutes", "under_60_minutes",
                "over_60_minutes"), UserPreferences.TIME_OPTIONS);
        assertEquals(List.of("free", "less_than_twenty", "less_than_fifty", "over_fifty"),
                UserPreferences.BUDGET_OPTIONS);
        assertEquals(List.of("indoor", "outdoor", "either"), UserPreferences.ACTIVITY_OPTIONS);
    }
}