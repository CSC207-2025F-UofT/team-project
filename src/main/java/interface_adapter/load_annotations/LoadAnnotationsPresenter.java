package interface_adapter.load_annotations;

import use_case.load_annotations.LoadAnnotationsOutputBoundary;
import use_case.load_annotations.LoadAnnotationsOutputData;

/** Converts load use-case results into view-model state. */
public final class LoadAnnotationsPresenter implements LoadAnnotationsOutputBoundary {
  private final LoadAnnotationsViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param annotationsViewModel view model updated with loaded annotations
   */
  public LoadAnnotationsPresenter(final LoadAnnotationsViewModel annotationsViewModel) {
    this.viewModel = annotationsViewModel;
  }

  @Override
  public void prepareSuccessView(final LoadAnnotationsOutputData outputData) {
    viewModel.showSuccess(outputData);
  }

  @Override
  public void prepareFailView(final String documentId, final String message) {
    viewModel.showError(
        documentId, message == null ? "Could not load annotations." : message);
  }
}