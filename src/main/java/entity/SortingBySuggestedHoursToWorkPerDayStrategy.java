package entity;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;


public class SortingBySuggestedHoursToWorkPerDayStrategy implements Comparator<StudentTask> {
  private final Double SUGGESTED_HOURS_TO_WORK_PER_DAY_DIFFERENCE_NEAR_EQUAL_TOLERANCE = 0.000001;

  private final SuggestedHoursToWorkPerDay suggestedHoursToWorkPerDay;

  SortingBySuggestedHoursToWorkPerDayStrategy(LocalDate today, StudentTaskUser user, List<StudentTask> tasks) {
    this.suggestedHoursToWorkPerDay = new SuggestedHoursToWorkPerDay(user, tasks, today);
  }

  @Override
  public int compare(StudentTask first, StudentTask second) {
    double firstSuggestedHoursToWorkPerDay = suggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(first);
    double secondSuggestedHoursToWorkPerDay = suggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(second);

    if (firstSuggestedHoursToWorkPerDay != secondSuggestedHoursToWorkPerDay) {
      int dueDateComparison = (new SortingByDueDateStrategy()).compare(first, second);
      return dueDateComparison;
    } else if (firstSuggestedHoursToWorkPerDay < secondSuggestedHoursToWorkPerDay) {
      return -1;
    } else {
      return 1;
    }
  }
}
