package use_case.task;

/** User actions on the task list. */
public interface TaskInputBoundary {
    void load();

    void add(String title);

    void edit(String id, String title);

    void remove(String id);

    void setCompleted(String id, boolean completed);
}
