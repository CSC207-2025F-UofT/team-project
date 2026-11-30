package interface_adapter.delete_task;

import use_case.delete_task.DeleteTaskInputBoundary;
import use_case.delete_task.DeleteTaskInputData;

/** Passes a confirmed deletion request to the Delete Task use case. */
public class DeleteTaskController {
    private final DeleteTaskInputBoundary inputBoundary;

    public DeleteTaskController(DeleteTaskInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    /** Uses the selected task ID and the ID of the currently signed-in user. */
    public void delete(int uniqueTaskId, int uniqueUserId) {
        inputBoundary.execute(new DeleteTaskInputData(uniqueTaskId, uniqueUserId));
    }
}
