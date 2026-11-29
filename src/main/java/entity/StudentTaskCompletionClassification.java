package entity;

import java.util.ArrayList;
import java.util.List;

public class StudentTaskCompletionClassification extends Classification<StudentTask, TaskCompletion> {
  public StudentTaskCompletionClassification(List<StudentTask> tasks){
    super(TaskCompletion.class);

    List<StudentTask> incompleteTasks = new ArrayList<>();
    List<StudentTask> completedTasks = new ArrayList<>();
    for (StudentTask task : tasks) {
      if (task.getCompletionProgress() < 100) {
        incompleteTasks.add(task);
      } else {
        completedTasks.add(task);
      }
    }

    this.setTasks(TaskCompletion.INCOMPLETE, incompleteTasks);
    this.setTasks(TaskCompletion.COMPLETED, completedTasks);
  }
}
