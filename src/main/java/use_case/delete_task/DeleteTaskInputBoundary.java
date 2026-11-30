package use_case.delete_task;

/** The input boundary for the Delete Task use case. */
public interface DeleteTaskInputBoundary {

    /**
     * Executes deletion after the user has confirmed the selected task.
     * @param inputData identifies the task and its owner
     */
    void execute(DeleteTaskInputData inputData);
}
