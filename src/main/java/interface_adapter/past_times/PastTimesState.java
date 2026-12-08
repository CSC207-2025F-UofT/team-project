package interface_adapter.past_times;

import entity.PuzzleType;
import use_case.view_past_times.DateRange;

import java.util.ArrayList;
import java.util.List;

/** Everything the Past Times view needs to display. Text is already formatted for display. */
public class PastTimesState {

    private PuzzleType puzzleType = PuzzleType.THREE;
    private DateRange dateRange = DateRange.ALL_TIME;
    private List<Row> rows = new ArrayList<>();
    private String errorMsg = "";

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public void setPuzzleType(PuzzleType puzzleType) {
        this.puzzleType = puzzleType;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public void setDateRange(DateRange dateRange) {
        this.dateRange = dateRange;
    }

    /** @return the past times to show, oldest first */
    public List<Row> getRows() {
        return rows;
    }

    public void setRows(List<Row> rows) {
        this.rows = rows;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    /** One past solve, as shown in the table and the histogram. */
    public static class Row {
        private final String dateText;
        private final String timeText;
        private final String scrambleText;
        /** Solve time in seconds, used as the bar height in the histogram */
        private final double seconds;

        public Row(String dateText, String timeText, String scrambleText, double seconds) {
            this.dateText = dateText;
            this.timeText = timeText;
            this.scrambleText = scrambleText;
            this.seconds = seconds;
        }

        public String getDateText() {
            return dateText;
        }

        public String getTimeText() {
            return timeText;
        }

        public String getScrambleText() {
            return scrambleText;
        }

        public double getSeconds() {
            return seconds;
        }
    }
}
