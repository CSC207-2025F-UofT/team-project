package entity;

import java.time.LocalDate;
import java.util.Comparator;

/**
 * Orders student tasks by suggested daily workload, with the largest workload first.
 *
 * <p>Equal workloads are ordered by earlier deadline, then by task title
 * ignoring case. Tasks due tomorrow have positive-infinity workloads and
 * therefore precede tasks with finite workloads.
 *
 * <p>The calling use case is responsible for selecting the logged-in user's
 * incomplete, non-overdue tasks before sorting.
 *
 * <p>The reference date is fixed when this strategy is constructed. Obtain a
 * new strategy when prioritizing tasks for a different day.
 */
public class SortingBySuggestedHoursToWorkPerDayStrategy implements Comparator<StudentTask> {
  /** Reference date shared by every comparison made by this strategy instance. */
  private final LocalDate today = LocalDate.now();

  /**
   * Creates a strategy using the current date as its fixed reference date.
   *
   * <p>Package access allows construction by
   * {@link StudentTaskSortingStrategyFactory} within the entity package.
   */
  SortingBySuggestedHoursToWorkPerDayStrategy() {
  }

  /**
   * Compares tasks by descending suggested daily workload.
   *
   * <p>When workloads are equal, including two positive infinities, the
   * comparison delegates to {@link SortingByDueDateStrategy} for deadline
   * and case-insensitive task-title tie-breakers.
   *
   * @param first the nonnull first task to compare
   * @param second the nonnull second task to compare
   * @return a negative value if first comes before second, a positive value
   *         if first comes after second, or zero if all sorting keys are equal
   * @throws IllegalArgumentException if either task is due on or before
   *                                  this strategy's reference date
   * @throws NullPointerException if either task is null
   */
  @Override
  public int compare(StudentTask first, StudentTask second) {
    double firstSuggestedHoursToWorkPerDay = SuggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(first, today);
    double secondSuggestedHoursToWorkPerDay = SuggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(second, today);

    // Equality handles two infinite workloads without subtracting infinity from infinity.
    if (firstSuggestedHoursToWorkPerDay == secondSuggestedHoursToWorkPerDay) {
      // The shared comparator handles both deadline and task-title tie-breakers.
      int dueDateComparison = (new SortingByDueDateStrategy()).compare(first, second);
      return dueDateComparison;
    } else if (firstSuggestedHoursToWorkPerDay > secondSuggestedHoursToWorkPerDay) {
      // A negative result places the task with the larger workload first.
      return -1;
    } else {
      return 1;
    }
  }
}