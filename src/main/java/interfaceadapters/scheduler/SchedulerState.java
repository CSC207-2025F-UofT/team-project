package interfaceadapters.scheduler;

import java.util.List;

/**
 * What the schedule generator screen shows: the generated focus blocks as text rows, the tasks that
 * did not fit, a status line and an error.
 *
 * <p>It only holds Strings, so it does not depend on the use case layer.
 */
public class SchedulerState {

  private final List<String> blockRows; // e.g. "Tue Dec 1  09:00-09:50  Essay"
  // titles of tasks (or leftover parts) that did not fit
  private final List<String> unscheduledRows;
  private final String status; // e.g. "Scheduled 7 focus blocks over 3 days"
  private final String error;
  private final FormValues formValues; // values to put into the form, null to leave the form alone

  /** The six form fields as text. A null field means "keep what the form already shows". */
  public static class FormValues {
    private final String startDate;
    private final String numberOfDays;
    private final String dayStart;
    private final String dayEnd;
    private final String focusLength;
    private final String breakLength;

    /**
     * Creates the form values. Any of them may be null.
     *
     * @param startDate first day, e.g. "2026-12-01"
     * @param numberOfDays how many days
     * @param dayStart when each day begins, e.g. "09:00"
     * @param dayEnd when each day ends
     * @param focusLength the longest focus block in minutes
     * @param breakLength the break between blocks in minutes
     */
    public FormValues(
        String startDate,
        String numberOfDays,
        String dayStart,
        String dayEnd,
        String focusLength,
        String breakLength) {
      this.startDate = startDate;
      this.numberOfDays = numberOfDays;
      this.dayStart = dayStart;
      this.dayEnd = dayEnd;
      this.focusLength = focusLength;
      this.breakLength = breakLength;
    }

    public String getStartDate() {
      return startDate;
    }

    public String getNumberOfDays() {
      return numberOfDays;
    }

    public String getDayStart() {
      return dayStart;
    }

    public String getDayEnd() {
      return dayEnd;
    }

    public String getFocusLength() {
      return focusLength;
    }

    public String getBreakLength() {
      return breakLength;
    }
  }

  /**
   * Creates a state that leaves the form's fields alone.
   *
   * @param blockRows the focus blocks as text (day, start and end time, title)
   * @param unscheduledRows the tasks that did not fit
   * @param status a summary line
   * @param error the error to show, or null if the last action worked
   */
  public SchedulerState(
      List<String> blockRows, List<String> unscheduledRows, String status, String error) {
    this(blockRows, unscheduledRows, status, error, null);
  }

  /**
   * Creates a state.
   *
   * @param blockRows the focus blocks as text (day, start and end time, title)
   * @param unscheduledRows the tasks that did not fit
   * @param status a summary line
   * @param error the error to show, or null if the last action worked
   * @param formValues values to put into the form, or null to leave the form alone
   */
  public SchedulerState(
      List<String> blockRows,
      List<String> unscheduledRows,
      String status,
      String error,
      FormValues formValues) {
    this.blockRows = List.copyOf(blockRows);
    this.unscheduledRows = List.copyOf(unscheduledRows);
    this.status = status;
    this.error = error; // null if last action worked
    this.formValues = formValues;
  }

  /**
   * Returns what the screen shows before the student has done anything.
   *
   * @return a state with no blocks and no error
   */
  public static SchedulerState empty() {
    return new SchedulerState(List.of(), List.of(), "No schedule generated yet.", null);
  }

  /**
   * Returns a copy of this state with an error message added.
   *
   * @param message the error to show
   * @return the new state; this one is not changed
   */
  public SchedulerState withError(String message) {
    return new SchedulerState(blockRows, unscheduledRows, status, message);
  }

  /**
   * Returns a copy of this state that asks the form to show these values. Used when the saved
   * settings are loaded.
   *
   * @param values the values to put into the form
   * @return the new state; this one is not changed
   */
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

  /**
   * Returns the error message to show.
   *
   * @return the message, or null if there is no error to show
   */
  public String getError() {
    return error;
  }

  /**
   * Returns the values the form should show.
   *
   * @return the values, or null if the form should keep what it shows
   */
  public FormValues getFormValues() {
    return formValues;
  }
}
