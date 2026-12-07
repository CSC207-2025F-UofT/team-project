package interface_adapter.delete_annotation;

import use_case.delete_annotation.DeleteAnnotationOutputBoundary;
import use_case.delete_annotation.DeleteAnnotationOutputData;

/** Presents delete annotation use-case results. */
public final class DeleteAnnotationPresenter implements DeleteAnnotationOutputBoundary {
  private final DeleteAnnotationViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param resultViewModel view model updated with deletion results
   */
  public DeleteAnnotationPresenter(final DeleteAnnotationViewModel resultViewModel) {
    this.viewModel = resultViewModel;
  }

  @Override
  public void prepareSuccessView(final DeleteAnnotationOutputData outputData) {
    viewModel.showSuccess(outputData.getAnnotationId());
  }

  @Override
  public void prepareFailView(final String message) {
    viewModel.showError(message == null ? "Could not delete annotation." : message);
  }
}