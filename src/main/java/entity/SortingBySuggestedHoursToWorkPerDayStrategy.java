package entity;

import java.time.LocalDate;
import java.util.Comparator;

public class SortingBySuggestedHoursToWorkPerDayStrategy implements Comparator<StudentTask> {
  private final LocalDate today = LocalDate.now();

  SortingBySuggestedHoursToWorkPerDayStrategy() {
  }

  @Override
  public int compare(StudentTask first, StudentTask second) {
    double firstSuggestedHoursToWorkPerDay = SuggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(first, today);
    double secondSuggestedHoursToWorkPerDay = SuggestedHoursToWorkPerDay.getSuggestedHoursToWorkPerDay(second, today);

    if (firstSuggestedHoursToWorkPerDay == secondSuggestedHoursToWorkPerDay) {
      int dueDateComparison = (new SortingByDueDateStrategy()).compare(first, second);
      return dueDateComparison;
    } else if (firstSuggestedHoursToWorkPerDay > secondSuggestedHoursToWorkPerDay) {
      return -1;
    } else {
      return 1;
    }
  }
}
