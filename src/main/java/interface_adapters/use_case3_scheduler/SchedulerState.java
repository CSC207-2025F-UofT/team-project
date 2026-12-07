package interface_adapters.use_case3_scheduler;

import java.util.List;

// What the schedule generator screen shows: the generated focus blocks as text rows,
// the tasks that did not fit, a status line and an error.
// Only holds Strings, so it does not depend on the use case layer.

public class SchedulerState {

    private final List<String> blockRows;        // e.g. "Tue Dec 1  09:00-09:50  Essay"
    private final List<String> unscheduledRows;  // titles of tasks (or leftover parts) that did not fit
    private final String status;                 // e.g. "Scheduled 7 focus blocks over 3 days"
    private final String error;
    private final FormValues formValues;         // values to put into the form, null to leave the form alone

    // The six form fields as text. A null field means "keep what the form already shows".
    public static class FormValues {
        private final String startDate;
        private final String numberOfDays;
        private final String dayStart;
        private final String dayEnd;
        private final String focusLength;
        private final String breakLength;

        public FormValues(String startDate, String numberOfDays, String dayStart,
                          String dayEnd, String focusLength, String breakLength) {
            this.startDate = startDate;
            this.numberOfDays = numberOfDays;
            this.dayStart = dayStart;
            this.dayEnd = dayEnd;
            this.focusLength = focusLength;
            this.breakLength = breakLength;
        }

        public String getStartDate() { return startDate; }
        public String getNumberOfDays() { return numberOfDays; }
        public String getDayStart() { return dayStart; }
        public String getDayEnd() { return dayEnd; }
        public String getFocusLength() { return focusLength; }
        public String getBreakLength() { return breakLength; }
    }

    public SchedulerState(List<String> blockRows, List<String> unscheduledRows, String status, String error) {
        this(blockRows, unscheduledRows, status, error, null);
    }

    public SchedulerState(List<String> blockRows, List<String> unscheduledRows, String status, String error,
                          FormValues formValues) {
        this.blockRows = List.copyOf(blockRows);
        this.unscheduledRows = List.copyOf(unscheduledRows);
        this.status = status;
        this.error = error; // null if last action worked
        this.formValues = formValues;
    }

    // What screen shows before student has done anything
    public static SchedulerState empty() {
        return new SchedulerState(List.of(), List.of(), "No schedule generated yet.", null);
    }

    // creates a new object with values same as old SchedulerState but with an errorMessage
    public SchedulerState withError(String message) {
        return new SchedulerState(blockRows, unscheduledRows, status, message);
    }

    // same state, but asking the form to show these values (used when the saved settings are loaded)
    public SchedulerState withFormValues(FormValues values) {
        return new SchedulerState(blockRows, unscheduledRows, status, error, values);
    }

    // getters
    public List<String> getBlockRows() {
        return blockRows;
    }

    public List<String> getUnscheduledRows() {
        return unscheduledRows;
    }

    public String getStatus() {
        return status;
    }

    // returns null if no error to show
    public String getError() {
        return error;
    }

    // returns null if the form should keep what it shows
    public FormValues getFormValues() {
        return formValues;
    }
}
