package usecase.managetasks;

public interface ManageTasksInputBoundary {
  void addTask(ManageTasksInputData input);

  void editTask(ManageTasksInputData input);

  void deleteTask(String id);

  void loadTasks();
}
