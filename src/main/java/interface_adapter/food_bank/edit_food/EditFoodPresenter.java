package interface_adapter.food_bank.edit_food;

import java.util.Objects;

import use_case.food_bank.edit_food.EditFoodOutputBoundary;
import use_case.food_bank.edit_food.EditFoodOutputData;

/**
 * Presenter for the Edit Food use case.
 *
 * <p>Converts the results of the Edit Food interactor
 * into presentation state that can be observed by the
 * Edit Food dialog.</p>
 *
 * <p>Implements the EditFoodOutputBoundary defined in
 * the use-case layer, keeping the interactor independent
 * of Swing and other user-interface details.</p>
 *
 * <p>Successful edits are communicated through the
 * EditFoodViewModel, allowing the dialog to close
 * and the Food Bank to refresh its contents.</p>
 */
public class EditFoodPresenter implements EditFoodOutputBoundary {

    private final EditFoodViewModel viewModel;

    /**
     * Constructs an Edit Food presenter.
     *
     * @param viewModel view model receiving presentation results
     * @throws NullPointerException if the view model is null
     */
    public EditFoodPresenter(EditFoodViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(
                viewModel, "Edit Food view model cannot be null.");
    }

    /**
     * Prepares the presentation state for a successful edit.
     *
     * <p>Records the updated food ID and a success message
     * in the view model. The view model notifies registered
     * listeners so the Edit Food dialog can respond.</p>
     *
     * @param outputData information about the updated food
     */
    @Override
    public void prepareSuccessView(EditFoodOutputData outputData) {
        viewModel.setSuccess(
                outputData.getFoodId(),
                "Food \"" + outputData.getName()
                        + "\" updated successfully.");
    }

    /**
     * Prepares the presentation state for an unsuccessful edit.
     *
     * <p>Stores the error message and notifies the dialog.
     * The dialog will remain open so the user can correct
     * the information and try again.</p>
     *
     * @param errorMessage description of the failure
     */
    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setFailure(errorMessage);
    }
}