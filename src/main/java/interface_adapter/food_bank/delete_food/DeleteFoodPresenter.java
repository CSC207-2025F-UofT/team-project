package interface_adapter.food_bank.delete_food;

import use_case.food_bank.delete_food.DeleteFoodOutputBoundary;
import use_case.food_bank.delete_food.DeleteFoodOutputData;

import java.util.Objects;

/**
 * Presenter for the Delete Food use case.
 *
 * <p>Converts the results of the Delete Food interactor
 * into presentation state that can be observed by the
 * Food Bank view.</p>
 *
 * <p>Implements the DeleteFoodOutputBoundary defined in
 * the use-case layer, keeping the interactor independent
 * of Swing and other user-interface details.</p>
 *
 * <p>Successful deletions are communicated through the
 * DeleteFoodViewModel, allowing the Food Bank to refresh
 * its contents and display an appropriate confirmation
 * message.</p>
 */
public class DeleteFoodPresenter
        implements DeleteFoodOutputBoundary {

    /** View model receiving deletion results. */
    private final DeleteFoodViewModel viewModel;

    /**
     * Constructs a Delete Food presenter.
     *
     * @param viewModel view model receiving presentation results
     * @throws NullPointerException if the view model is null
     */
    public DeleteFoodPresenter(DeleteFoodViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(
                viewModel, "Delete Food view model cannot be null.");
    }

    /**
     * Prepares the presentation state after a successful deletion.
     *
     * <p>Stores the deleted food's ID and a success message
     * in the view model. The view model notifies registered
     * listeners so the Food Bank can update its display.</p>
     *
     * @param outputData information about the deleted food
     */
    @Override
    public void prepareSuccessView(DeleteFoodOutputData outputData) {
        viewModel.setSuccess(
                outputData.getFoodId(),
                "Food \"" + outputData.getName()
                        + "\" deleted successfully.");
    }

    /**
     * Prepares the presentation state after an unsuccessful deletion.
     *
     * <p>Forwards the error message to the view model.
     * The Food Bank can display this message without
     * removing the selected row from the table.</p>
     *
     * @param errorMessage description of the deletion failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setFailure(errorMessage);
    }
}