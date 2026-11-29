package entity;

import java.util.Comparator;

public class SortingByDueDateStrategy implements Comparator<StudentTask> {

  SortingByDueDateStrategy(){
  }

  @Override
  public int compare(StudentTask first, StudentTask second) {
    int deadlineComparison = first.getDeadline().compareTo(second.getDeadline());

    if (deadlineComparison != 0) {
      return deadlineComparison;
    } else {
      int titleComparison = first.getTitle().compareToIgnoreCase(second.getTitle());
      return titleComparison;
    }
  }
}
