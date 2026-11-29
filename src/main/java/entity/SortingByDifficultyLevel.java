package entity;

import java.util.Comparator;

public class SortingByDifficultyLevel implements Comparator<StudentTask> {

  SortingByDifficultyLevel() {
  }

  @Override
  public int compare(StudentTask first, StudentTask second) {
    int difficultyComparison = first.getDifficultyLevel().compareTo(second.getDifficultyLevel());

    if (difficultyComparison != 0) {
      return difficultyComparison;
    } else {
      int dueDateComparison = (new SortingByDueDateStrategy()).compare(first, second);
      return dueDateComparison;
    }
  }
}
