package interface_adapter.recommend;

import java.util.Map;

/**
 * Turns the category codes stored in SideQuest and UserPreferences (time and budget)
 * into the text shown to the user. Used by both the presenter (quest cards) and the
 * questionnaire view (radio buttons), so the wording stays the same on both screens.
 */
public final class OptionLabels {

    private static final Map<String, String> LABELS = Map.of(
            "under_10_minutes", "Under 10 min",
            "under_30_minutes", "Under 30 min",
            "under_60_minutes", "Under 1 hour",
            "over_60_minutes", "Over 1 hour",
            "free", "Free",
            "less_than_twenty", "Under $20",
            "less_than_fifty", "Under $50",
            "over_fifty", "Over $50");

    private OptionLabels() {
    }

    /** Returns the display text for a code, or the code itself if it has no label. */
    public static String label(String code) {
        return LABELS.getOrDefault(code, code);
    }
}