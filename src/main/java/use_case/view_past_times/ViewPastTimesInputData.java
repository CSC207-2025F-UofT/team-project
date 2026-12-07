package use_case.view_past_times;

import entity.PuzzleType;

/** The filters the user selected in the Past Times view. */
public class ViewPastTimesInputData {
    private final PuzzleType puzzleType;
    private final DateRange dateRange;

    public ViewPastTimesInputData(PuzzleType puzzleType, DateRange dateRange) {
        this.puzzleType = puzzleType;
        this.dateRange = dateRange;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public DateRange getDateRange() {
        return dateRange;
    }
}
