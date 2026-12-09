package use_case.diet_history;

import java.time.LocalDate;

/**
 * Contains the selected week start date.
 */
public final class DietHistoryInputData {

    private final LocalDate weekStart;

    /**
     * Creates a new diet history input data instance.
     *
     * @param weekStart the Sunday of the selected week
     */
    public DietHistoryInputData(LocalDate weekStart) {
        this.weekStart = weekStart;
    }

    /**
     * Returns the week start.
     *
     * @return the week start
     */
    public LocalDate getWeekStart() {
        return weekStart;
    }
}
