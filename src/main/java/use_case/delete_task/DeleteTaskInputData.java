package use_case.delete_task;

/** Identifies the selected task of the currently signed-in user. */
public class DeleteTaskInputData {
    private final int uniqueTaskId;
    private final int uniqueUserId;

    public DeleteTaskInputData(int uniqueTaskId, int uniqueUserId) {
        this.uniqueTaskId = uniqueTaskId;
        this.uniqueUserId = uniqueUserId;
    }

    public int getUniqueTaskId() {
        return uniqueTaskId;
    }

    public int getUniqueUserId() {
        return uniqueUserId;
    }
}
