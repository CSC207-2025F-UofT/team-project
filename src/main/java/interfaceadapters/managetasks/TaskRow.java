package interfaceadapters.managetasks;

/** One row on the to-do list screen, with every value already turned into display text. */
public class TaskRow {

  private final String taskId; // not shown, it is sent back to controller for edit/delete task
  private final String title;
  private final String description;
  private final int estimatedMinutes;
  private final String durationLabel;
  private final String completed;
  private final String statusLabel;

  /**
   * Creates a row.
   *
   * @param taskId the task's id; not shown, but sent back to the controller for edit or delete
   * @param title the task's title
   * @param description the task's details
   * @param estimatedMinutes the estimate as a number, used to fill the edit form
   * @param durationLabel the estimate as display text, e.g. "1 h 30 min"
   * @param completed the stored status: "YES", "NO" or "NA"
   * @param statusLabel the status as display text, e.g. "Done"
   */
  public TaskRow(
      String taskId,
      String title,
      String description,
      int estimatedMinutes,
      String durationLabel,
      String completed,
      String statusLabel) {
    this.taskId = taskId;
    this.title = title;
    this.description = description;
    this.estimatedMinutes = estimatedMinutes;
    this.durationLabel = durationLabel; // for View since it has to be a String
    this.completed = completed;
    this.statusLabel = statusLabel; // for View since it has to be a String
  }

  // getters
  public String getTaskId() {
    return taskId;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public int getEstimatedMinutes() {
    return estimatedMinutes;
  }

  public String getDurationLabel() {
    return durationLabel;
  }

  public String getCompleted() {
    return completed;
  }

  public String getStatusLabel() {
    return statusLabel;
  }
}
