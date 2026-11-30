package entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class SuggestedHoursToWorkPerDay {

  public static double getSuggestedHoursToWorkPerDay(StudentTask task, LocalDate today) {
    long daysLeft = ChronoUnit.DAYS.between(today, task.getDeadline());
    if (daysLeft <= 0) {
      throw new IllegalArgumentException("Task is OVERDUE! Deadline of the task should not be on or before today.");
    } else if (daysLeft == 1) {
      return Double.POSITIVE_INFINITY;
    } else {
      double estimatedHoursToCompleteTask = task.getEstimatedHoursToCompleteTask();
      double percentageCompletionProgress = ((double) task.getCompletionProgress()) / 100;
      double estimatedRemainingHoursToCompleteTask =
          estimatedHoursToCompleteTask * (1 - percentageCompletionProgress);
      return estimatedRemainingHoursToCompleteTask / (daysLeft - 1);
    }
  }
}
