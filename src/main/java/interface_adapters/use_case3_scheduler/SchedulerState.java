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

    public SchedulerState(List<String> blockRows, List<String> unscheduledRows, String status, String error) {
        this.blockRows = List.copyOf(blockRows);
        this.unscheduledRows = List.copyOf(unscheduledRows);
        this.status = status;
        this.error = error; // null if last action worked
    }

    // What screen shows before student has done anything
    public static SchedulerState empty() {
        return new SchedulerState(List.of(), List.of(), "No schedule generated yet.", null);
    }

    // creates a new object with values same as old SchedulerState but with an errorMessage
    public SchedulerState withError(String message) {
        return new SchedulerState(blockRows, unscheduledRows, status, message);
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
}