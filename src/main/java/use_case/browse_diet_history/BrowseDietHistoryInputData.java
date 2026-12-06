package use_case.browse_diet_history;

import java.time.LocalDate;

/**
 * Contains the selected week start date.
 */
public final class BrowseDietHistoryInputData {

    private final LocalDate weekStart;

    public BrowseDietHistoryInputData(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }
}
