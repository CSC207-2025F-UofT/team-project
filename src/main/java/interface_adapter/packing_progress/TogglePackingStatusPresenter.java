package interface_adapter.packing_progress;

import interface_adapter.packing_checklist.PackingChecklistViewModel;
import use_case.packing_progress.TogglePackingStatusOutputBoundary;

public class TogglePackingStatusPresenter implements TogglePackingStatusOutputBoundary {

  private final PackingChecklistViewModel viewModel;

  public TogglePackingStatusPresenter(
      PackingChecklistViewModel viewModel) {

    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(String message) {

    viewModel.setError("");
    viewModel.setSuccessMessage(message);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String error) {

    viewModel.setSuccessMessage("");
    viewModel.setError(error);
    viewModel.firePropertyChanged();
  }
}
