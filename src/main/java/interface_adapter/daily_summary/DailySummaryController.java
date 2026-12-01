package interface_adapter.daily_summary;

import use_case.daily_summary.DailySummaryInputBoundary;
import use_case.daily_summary.DailySummaryInputData;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Controller for the daily summary use case.
 */
public class DailySummaryController {

    private final DailySummaryInputBoundary interactor;

    /**
     * Creates the daily summary controller.
     *
     * @param interactor the input boundary for the use case
     */
    public DailySummaryController(
            DailySummaryInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    /**
     * Requests the daily summary for the selected date.
     *
     * @param date the selected date
     */
    public void execute(LocalDate date) {
        DailySummaryInputData inputData =
                new DailySummaryInputData(date);

        interactor.execute(inputData);
    }
}
