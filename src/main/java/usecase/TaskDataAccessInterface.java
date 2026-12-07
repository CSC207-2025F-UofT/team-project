package usecase;

import entity.Task;
import java.util.List;

/**
 * Storage for to-do list tasks. Use cases depend on this interface, not on a concrete file or
 * database.
 */
public interface TaskDataAccessInterface {
  /**
   * Saves a task, replacing any stored task with the same id.
   *
   * @param task the task to save
   */
  void saveTask(Task task);

  /**
   * Finds a task by id.
   *
   * @param id the task's id
   * @return the task, or null if there is none with that id
   */
  Task getTask(String id);

  /**
   * Deletes the task with the given id.
   *
   * @param id the task's id
   * @return true if a task was deleted
   */
  boolean deleteTask(String id);

  /**
   * Returns every stored task.
   *
   * @return all tasks; empty if there are none
   */
  List<Task> getAllTasks();
}
