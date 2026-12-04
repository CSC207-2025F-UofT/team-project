package interface_adapter.create_food;

import use_case.create_food.CreateFoodOutputBoundary;
import use_case.create_food.CreateFoodOutputData;

/**
 * Presenter for creating a food event.
 */
public class CreateFoodPresenter implements CreateFoodOutputBoundary {

  private final CreateFoodViewModel viewModel;

  /**
   * Constructs a CreateFoodPresenter.
   *
   * @param viewModel the view model for creating food events
   */
  public CreateFoodPresenter(CreateFoodViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Updates the view model when creating a food event successfully.
   *
   * @param outputData the result of creating the food event
   */
  @Override
  public void prepareSuccessView(CreateFoodOutputData outputData) {
    viewModel.setEventId(outputData.getEventId());
    viewModel.setMessage("Food event created successfully");
    viewModel.setSuccess(true);
  }

  /**
   * Updates the view model when creating a food event fails.
   *
   * @param errorMessage the reason for the failure
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setEventId("");
    viewModel.setMessage(errorMessage);
    viewModel.setSuccess(false);
  }
}
