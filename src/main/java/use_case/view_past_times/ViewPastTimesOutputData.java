package use_case.view_past_times;

import entity.PuzzleType;

import java.time.LocalDate;
import java.util.List;

/** The user's past times matching the selected filters, oldest first. */
public class ViewPastTimesOutputData {
    private final PuzzleType puzzleType;
    private final DateRange dateRange;
    private final List<Entry> entries;

    public ViewPastTimesOutputData(PuzzleType puzzleType, DateRange dateRange, List<Entry> entries) {
        this.puzzleType = puzzleType;
        this.dateRange = dateRange;
        this.entries = entries;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    /** One past solve. */
    public static class Entry {
        private final LocalDate date;
        /** solveTime in milliseconds */
        private final long solveTime;
        private final String scramble;

        public Entry(LocalDate date, long solveTime, String scramble) {
            this.date = date;
            this.solveTime = solveTime;
            this.scramble = scramble;
        }

        public LocalDate getDate() {
            return date;
        }

        public long getSolveTime() {
            return solveTime;
        }

        public String getScramble() {
            return scramble;
        }
    }
}
