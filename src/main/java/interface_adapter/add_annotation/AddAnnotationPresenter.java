package interface_adapter.add_annotation;

import use_case.add_annotation.AddAnnotationOutputBoundary;
import use_case.add_annotation.AddAnnotationOutputData;

/**
 * Presenter for the annotation use case.
 */
public final class AddAnnotationPresenter implements AddAnnotationOutputBoundary {
  /** View model updated by this presenter. */
  private final AddAnnotationViewModel viewModel;

  /**
   * Constructs an annotation presenter.
   *
  * @param annotationViewModel the view model to update
   */
  public AddAnnotationPresenter(final AddAnnotationViewModel annotationViewModel) {
    this.viewModel = annotationViewModel;
  }

  @Override
  public void prepareSuccessView(final AddAnnotationOutputData outputData) {
    viewModel.showSuccess("Annotation saved: " + outputData.getAnnotationId());
  }

  @Override
  public void prepareFailView(final String error) {
    viewModel.showError(error == null ? "Unable to save annotation." : error);
  }
}
