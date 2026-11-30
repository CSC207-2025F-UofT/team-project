package entity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuggestedHoursToWorkPerDay {
  private final Map<Integer, Double> tasksSuggestedHoursToWorkPerDay;
  private final int uniqueUserId;

  public SuggestedHoursToWorkPerDay(StudentTaskUser user, List<StudentTask> tasks, LocalDate today){
    tasksSuggestedHoursToWorkPerDay = new HashMap<Integer, Double>();
    this.uniqueUserId = user.getUniqueUserId();

    for (StudentTask task : tasks) {
      if (task.getUniqueUserId() != uniqueUserId) {
        throw new IllegalArgumentException(
            "The task does not belong to the user. Their unique user ID do not match."
        );
      }

      long daysLeft = ChronoUnit.DAYS.between(today, task.getDeadline());
      if (daysLeft <= 0) {
        throw new IllegalArgumentException("Deadline of the task should not be on or before today.");
      } else if (daysLeft == 1) {
        tasksSuggestedHoursToWorkPerDay.put(task.getUniqueTaskId(), Double.POSITIVE_INFINITY);
      } else {
        double estimatedHoursToCompleteTask = task.getEstimatedHoursToCompleteTask();
        double percentageCompletionProgress = ((double) task.getCompletionProgress()) / 100;
        double estimatedRemainingHoursToCompleteTask =
            estimatedHoursToCompleteTask * (1 - percentageCompletionProgress);
        tasksSuggestedHoursToWorkPerDay.put(
            task.getUniqueTaskId(), estimatedRemainingHoursToCompleteTask / (daysLeft - 1));
      }
    }
  }

  public double getSuggestedHoursToWorkPerDay(StudentTask task) {
    if (this.uniqueUserId != task.getUniqueUserId()) {
      throw new IllegalArgumentException(
          "The unique user ID supplied does not match the one used for calculation in the system."
      );
    } else if (!this.tasksSuggestedHoursToWorkPerDay.containsKey(task.getUniqueTaskId())) {
      throw new IllegalArgumentException(
          "The unique task ID supplied does not match the existing tasks calculated in the system."
      );
    } else {
      return tasksSuggestedHoursToWorkPerDay.get(task.getUniqueTaskId());
    }
  }
}
