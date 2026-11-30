package interface_adapter.delete_task;

import use_case.delete_task.DeleteTaskOutputBoundary;
import use_case.delete_task.DeleteTaskOutputData;

/** Converts the deletion outcome into a view model result. */
public class DeleteTaskPresenter implements DeleteTaskOutputBoundary {
    private final DeleteTaskViewModel viewModel;

    public DeleteTaskPresenter(DeleteTaskViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(DeleteTaskOutputData outputData) {
        viewModel.publish(outputData, "Task deleted.");
    }

    @Override
    public void prepareFailView(String message) {
        viewModel.publish(null, message);
    }
}
