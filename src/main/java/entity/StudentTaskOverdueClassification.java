package entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Groups student tasks as incoming or overdue relative to a supplied date.
 *
 * <p>A task is overdue when its deadline is today or earlier. A task is
 * incoming only when its deadline is strictly after today.
 *
 * <p>This classification checks deadlines only, regardless of completion
 * progress. Callers that need only incomplete tasks must filter separately.
 *
 * <p>Group membership is determined during construction. Later changes to
 * task deadlines or the passage of time do not automatically regroup tasks.
 * The groups contain references to the original task objects.
 */
public class StudentTaskOverdueClassification extends Classification<StudentTask, TaskDue> {
  /**
   * Classifies the supplied tasks while preserving their relative order
   * within each group. The supplied list is not modified.
   *
   * @param tasks the nonnull list of nonnull tasks to classify
   * @param today the nonnull reference date used as today
   */
  public StudentTaskOverdueClassification(List<StudentTask> tasks, LocalDate today) {
    // Initialize an empty group for each TaskDue value.
    super(TaskDue.class);

    List<StudentTask> overdueTasks = new ArrayList<>();
    List<StudentTask> incomingTasks = new ArrayList<>();
    for (StudentTask task : tasks) {
      if (task.getDeadline().isAfter(today)) {
        incomingTasks.add(task);
      } else {
        // Tasks become overdue at midnight at the start of their due date,
        // so a deadline equal to today belongs in the overdue group.
        overdueTasks.add(task);
      }
    }

    this.setTasks(TaskDue.INCOMING, incomingTasks);
    this.setTasks(TaskDue.OVERDUE, overdueTasks);
  }
}