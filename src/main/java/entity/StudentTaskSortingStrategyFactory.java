package entity;

import java.time.LocalDate;
import java.util.Comparator;

public class StudentTaskSortingStrategyFactory {
  public StudentTaskSortingStrategyFactory() {
  }

  public Comparator<StudentTask> createStrategy(SortingStrategy strategy) {
    switch (strategy) {
      case BY_DUE_DATE:
        return new SortingByDueDateStrategy();
      case BY_DIFFICULTY_LEVEL:
        return new SortingByDifficultyLevel();
      case BY_SUGGESTED_HOURS_TO_WORK_PER_DAY:
        return new SortingBySuggestedHoursToWorkPerDayStrategy(LocalDate.now());
      default:
        throw new UnsupportedOperationException("Not implemented yet");
    }
  }
}
