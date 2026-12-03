package entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calculates suggested daily workloads for student tasks using a supplied
 * reference date.
 *
 * <p>Callers should supply incomplete tasks when using the result for
 * prioritization. Task selection and presentation are handled by the caller.
 */
public class SuggestedHoursToWorkPerDay {

  /**
   * Calculates the remaining workload divided by the number of calendar days
   * strictly between today and the task's deadline.
   *
   * <p>Remaining workload is the estimated total hours multiplied by the
   * remaining completion fraction. Both today and the deadline are excluded
   * from the available workdays.
   *
   * <p>A task due tomorrow receives positive infinity so it ranks above tasks
   * with finite daily workloads. Tasks due today or earlier are overdue and
   * rejected.
   *
   * @param task the nonnull task whose suggested daily workload is calculated
   * @param today the nonnull reference date used as today
   * @return the suggested hours per day, or {@link Double#POSITIVE_INFINITY}
   *         when the task is due tomorrow
   * @throws IllegalArgumentException if the deadline is today or earlier
   * @throws NullPointerException if task or today is null
   */
  public static double getSuggestedHoursToWorkPerDay(StudentTask task, LocalDate today) {
    long daysLeft = ChronoUnit.DAYS.between(today, task.getDeadline());
    // Tasks become overdue at the start of their due date.
    if (daysLeft <= 0) {
      throw new IllegalArgumentException("Task is OVERDUE! Deadline of the task should not be on or before today.");
    } else if (daysLeft == 1) {
      // No intervening workdays remain; infinity represents urgent priority.
      return Double.POSITIVE_INFINITY;
    } else {
      double estimatedHoursToCompleteTask = task.getEstimatedHoursToCompleteTask();
      // Convert the integer completion percentage into a fraction.
      double percentageCompletionProgress = ((double) task.getCompletionProgress()) / 100;
      double estimatedRemainingHoursToCompleteTask =
          estimatedHoursToCompleteTask * (1 - percentageCompletionProgress);
      // Exactly daysLeft - 1 calendar days lie strictly between the two dates.
      return estimatedRemainingHoursToCompleteTask / (daysLeft - 1);
    }
  }
}