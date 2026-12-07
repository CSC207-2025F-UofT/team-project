package use_case.diet_history;

import java.time.LocalDate;

/**
 * Contains the selected week start date.
 */
public final class DietHistoryInputData {

    private final LocalDate weekStart;

    public DietHistoryInputData(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    public LocalDate getWeekStart() {
        return weekStart;
    }
}
