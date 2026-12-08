package entity;

/**
 * One item on the student's to-do list.
 *
 * <p>Tasks are immutable: editing a task means saving a new Task with the same id.
 */
public class Task {
  private final String id;
  private final String title;
  private final int estimatedMinutes;
  private final String description; // optional, "" if user didn't input any
  private final String completed; // has to be "NA", "YES" or "NO" stripped and in uppercase

  /**
   * Creates a task, cleaning up the text fields.
   *
   * @param id unique id of the task
   * @param title name of the task; must not be blank
   * @param estimatedMinutes how long the task should take; must be greater than 0
   * @param description optional details; null is stored as ""
   * @param completed "YES", "NO" or "NA" (case and surrounding spaces are ignored)
   * @throws IllegalArgumentException if any value is missing or invalid
   */
  public Task(String id, String title, int estimatedMinutes, String description, String completed) {
    if (id == null) {
      throw new IllegalArgumentException("Task id is required");
    }
    if (title == null || title.isBlank()) {
      throw new IllegalArgumentException("Task title cannot be empty");
    }
    if (estimatedMinutes <= 0) {
      throw new IllegalArgumentException("Estimated time must be greater than 0 minutes");
    }
    if (completed == null) {
      throw new IllegalArgumentException("Completed must be \"YES\" or \"NO\" or \"NA\"");
    }
    String status = completed.strip().toUpperCase();
    if (!(status.equals("YES") || status.equals("NO") || status.equals("NA"))) {
      throw new IllegalArgumentException("Completed must be \"YES\" or \"NO\" or \"NA\"");
    }
    this.id = id;
    this.title = title.strip();
    this.estimatedMinutes = estimatedMinutes;
    if (description == null) {
      this.description = "";
    } else {
      this.description = description.strip();
    }
    this.completed = status;
  }

  // getters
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
