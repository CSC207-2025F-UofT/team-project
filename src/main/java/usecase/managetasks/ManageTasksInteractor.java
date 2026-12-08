package usecase.managetasks;

import entity.Task;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import usecase.TaskDataAccessInterface;

/**
 * The to-do list use case (use case 1): adds, edits, deletes and lists tasks.
 *
 * <p>After every change it sends the whole updated list to the presenter, so the view always shows
 * exactly what is stored.
 */
public class ManageTasksInteractor implements ManageTasksInputBoundary {
  private static final String TASK_NOT_FOUND = "That task no longer exists";

  private final ManageTasksOutputBoundary presenter;
  private final TaskDataAccessInterface taskStorage;

  /**
   * Creates the interactor.
   *
   * @param presenter where results and error messages are sent
   * @param taskStorage where tasks are saved and loaded
   */
  public ManageTasksInteractor(
      ManageTasksOutputBoundary presenter, TaskDataAccessInterface taskStorage) {
    this.presenter = presenter;
    this.taskStorage = taskStorage;
  }

  // use case methods

  @Override
  public void addTask(ManageTasksInputData input) {
    String newId = UUID.randomUUID().toString(); // generate a random ID to store
    saveAndPresentTask(newId, input);
  }

  @Override
  public void editTask(ManageTasksInputData input) {
    String id = input.getTaskId();
    if (id == null || taskStorage.getTask(id) == null) {
      presenter.prepareFailView(TASK_NOT_FOUND);
      return;
    }
    saveAndPresentTask(id, input);
  }

  @Override
  public void deleteTask(String taskId) {
    // deleteTask in storage returns True if a task with taskId is deleted
    if (taskId == null || !taskStorage.deleteTask(taskId)) {
      presenter.prepareFailView(TASK_NOT_FOUND);
      return;
    }
    presentTaskList();
  }

  @Override
  public void loadTasks() {
    presentTaskList();
  }

  // helper functions

  /**
   * Builds a task from the input, saves it and shows the updated list.
   *
   * <p>If the input is invalid (for example a blank title), the error message is shown instead and
   * nothing is saved.
   *
   * @param id the id to save the task under
   * @param input the task's details
   */
  public void saveAndPresentTask(String id, ManageTasksInputData input) {
    Task task;
    try {
      task =
          new Task(
              id,
              input.getTitle(),
              input.getEstimatedMinutes(),
              input.getDescription(),
              input.getCompleted());
    } catch (IllegalArgumentException invalid) {
      presenter.prepareFailView(invalid.getMessage());
      return;
    }
    taskStorage.saveTask(task);
    presentTaskList();
  }

  /** Sends every stored task, plus their total estimated time, to the presenter. */
  public void presentTaskList() {
    List<TaskData> rows = new ArrayList<>();
    int totalMinutes = 0;

    for (Task t : taskStorage.getAllTasks()) {
      rows.add(
          new TaskData(
              t.getId(),
              t.getTitle(),
              t.getEstimatedMinutes(),
              t.getDescription(),
              t.getCompleted()));
      totalMinutes += t.getEstimatedMinutes();
    }

    presenter.prepareSuccessView(new ManageTasksOutputData(rows, totalMinutes));
  }
}
