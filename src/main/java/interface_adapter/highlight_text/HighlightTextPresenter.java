package interface_adapter.highlight_text;

import use_case.highlight_text.HighlightTextOutputBoundary;
import use_case.highlight_text.HighlightTextOutputData;

/** Writes highlight results into the view model. */
public final class HighlightTextPresenter implements HighlightTextOutputBoundary {
  /** View model updated by this presenter. */
  private final HighlightTextViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param highlightViewModel the view model to update
   */
  public HighlightTextPresenter(final HighlightTextViewModel highlightViewModel) {
    this.viewModel = highlightViewModel;
  }

  @Override
  public void prepareSuccessView(final HighlightTextOutputData outputData) {
    viewModel.setState(
        new HighlightTextViewModelState(
            true,
            "Highlighted " + outputData.getText().length() + " characters.",
            outputData.getAnnotationId(),
            outputData.getPage(),
            outputData.getStartIndex(),
            outputData.getEndIndex(),
            outputData.getText()));
  }

  @Override
  public void prepareFailView(final String error) {
    viewModel.setState(
        new HighlightTextViewModelState(
            false, error == null ? "Could not highlight the text." : error, null, 0, 0, 0, ""));
  }
}
