package use_case.delete_task;

/** Identifies the successfully deleted task so the caller can refresh the task list. */
public class DeleteTaskOutputData {
    private final int uniqueTaskId;
    private final int uniqueUserId;

    public DeleteTaskOutputData(int uniqueTaskId, int uniqueUserId) {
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
