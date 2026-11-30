package use_case.delete_task;

/** Deletes an existing task after the user has confirmed the deletion. */
public class DeleteTaskInteractor implements DeleteTaskInputBoundary {
    private final DeleteTaskUserDataAccessInterface deleteTaskDataAccessObject;
    private final DeleteTaskOutputBoundary deleteTaskPresenter;

    public DeleteTaskInteractor(DeleteTaskUserDataAccessInterface deleteTaskDataAccessObject,
                                DeleteTaskOutputBoundary deleteTaskPresenter) {
        this.deleteTaskDataAccessObject = deleteTaskDataAccessObject;
        this.deleteTaskPresenter = deleteTaskPresenter;
    }

    @Override
    public void execute(DeleteTaskInputData inputData) {
        int taskId = inputData.getUniqueTaskId();
        int userId = inputData.getUniqueUserId();

        boolean deleted = deleteTaskDataAccessObject.delete(userId, taskId);

        if (!deleted) {
            deleteTaskPresenter.prepareFailView("Task could not be deleted.");
            return;
        }

        DeleteTaskOutputData outputData = new DeleteTaskOutputData(taskId, userId);
        deleteTaskPresenter.prepareSuccessView(outputData);
    }
}
