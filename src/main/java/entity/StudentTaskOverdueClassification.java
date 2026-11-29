package entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentTaskOverdueClassification extends Classification<StudentTask, TaskDue> {
  public StudentTaskOverdueClassification(List<StudentTask> tasks, LocalDate today) {
    super(TaskDue.class);

    List<StudentTask> overdueTasks = new ArrayList<>();
    List<StudentTask> incomingTasks = new ArrayList<>();
    for (StudentTask task : tasks) {
      if (task.getDeadline().isAfter(today)) {
        incomingTasks.add(task);
      } else {
        overdueTasks.add(task);
      }
    }

    this.setTasks(TaskDue.INCOMING, incomingTasks);
    this.setTasks(TaskDue.OVERDUE, overdueTasks);
  }
}
