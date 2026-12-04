package use_case.daily_summary;

import java.time.LocalDate;

/**
 * Data transfer object for the daily summary input.
 */
public class DailySummaryInputData {

    private final LocalDate date;

    /**
     * Creates input data for the selected date.
     *
     * @param date the date to view
     */
    public DailySummaryInputData(LocalDate date) {
        this.date = date;
    }

    /**
     * Returns the selected date.
     *
     * @return the selected date
     */
    public LocalDate getDate() {
        return date;
    }
}
