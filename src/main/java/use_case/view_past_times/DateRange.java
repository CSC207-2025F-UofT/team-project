package use_case.view_past_times;

import java.time.LocalDate;

/** Preset date ranges the user can filter their past times by. */
public enum DateRange {
    LAST_7_DAYS(7, "Last 7 days"),
    LAST_30_DAYS(30, "Last 30 days"),
    LAST_365_DAYS(365, "Last 365 days"),
    ALL_TIME(null, "All time");

    /** Number of days in the range (including today), or null for no limit */
    private final Integer days;
    private final String displayName;

    DateRange(Integer days, String displayName) {
        this.days = days;
        this.displayName = displayName;
    }

    /** @return the first date in the range, or null if the range has no start */
    public LocalDate getStartDate(LocalDate today) {
        if (days == null) {
            return null;
        }
        return today.minusDays(days - 1);
    }

    @Override
    public String toString() {
        return displayName;
    }
}
