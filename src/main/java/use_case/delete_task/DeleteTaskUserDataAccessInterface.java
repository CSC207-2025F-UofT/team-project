package use_case.delete_task;

/** The task-storage operation required by the Delete Task use case. */
public interface DeleteTaskUserDataAccessInterface {

    /**
     * Deletes the task identified by both IDs. Task IDs are scoped to their owners.
     * A persistent implementation must successfully remove the stored task before
     * returning true. If the task cannot be found or the deletion fails, the stored
     * tasks must remain unchanged.
     *
     * @param uniqueUserId the ID of the currently signed-in user
     * @param uniqueTaskId the ID of the selected task
     * @return true if the task was successfully deleted, false otherwise
     */
    boolean delete(int uniqueUserId, int uniqueTaskId);
}
