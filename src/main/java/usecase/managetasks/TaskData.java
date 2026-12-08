package usecase.managetasks;

/**
 * A plain copy of a Task, used to send task details to the presenter and view.
 *
 * <p>The outer layers get this copy instead of the Task entity itself, which keeps them loosely
 * coupled to the entity.
 */
public class TaskData {
  private final String id; // kept so the view can send it back for edit/delete
  private final String title;
  private final int estimatedMinutes;
  private final String description; // "" if none (Task never stores null)
  private final String completed; // "NA", "YES" or "NO", always in capitals

  /**
   * Creates the copy.
   *
   * @param id the task's id, kept so the view can send it back for edit or delete
   * @param title the task's title
   * @param estimatedMinutes how long the task should take
   * @param description details, or "" if none
   * @param completed "NA", "YES" or "NO"
   */
  public TaskData(
      String id, String title, int estimatedMinutes, String description, String completed) {
    this.id = id;
    this.title = title;
    this.estimatedMinutes = estimatedMinutes;
    this.description = description;
    this.completed = completed;
  }

  public String getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public int getEstimatedMinutes() {
    return estimatedMinutes;
  }

  public String getDescription() {
    return description;
  }

  public String getCompleted() {
    return completed;
  }
}
