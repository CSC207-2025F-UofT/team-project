package interface_adapter.trip_memories;

import use_case.trip_memories.ViewTripMemoriesOutputBoundary;
import use_case.trip_memories.ViewTripMemoriesOutputData;

public class ViewTripMemoriesPresenter implements ViewTripMemoriesOutputBoundary {
  private final ViewTripMemoriesViewModel viewModel;

  public ViewTripMemoriesPresenter(
      ViewTripMemoriesViewModel viewModel) {

    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(
      ViewTripMemoriesOutputData outputData) {

    viewModel.setData(outputData);
  }

  @Override
  public void prepareFailView(String error) {

    viewModel.setError(error);
  }
}
