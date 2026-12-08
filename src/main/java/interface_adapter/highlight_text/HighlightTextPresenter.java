package interface_adapter.highlight_text;

import java.util.Collections;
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
    final String message;
    if (!outputData.isRemoval()) {
      message = "Highlighted " + outputData.getText().length() + " characters.";
    } else if (outputData.getRemovedAnnotationIds().size() == 1) {
      message = "Removed the highlight.";
    } else {
      message = "Removed " + outputData.getRemovedAnnotationIds().size() + " highlights.";
    }
    viewModel.setState(
        new HighlightTextViewModelState(
            true,
            message,
            outputData.getAnnotationId(),
            outputData.getRemovedAnnotationIds(),
            outputData.getPage(),
            outputData.getStartIndex(),
            outputData.getEndIndex(),
            outputData.getText()));
  }

  @Override
  public void prepareFailView(final String error) {
    viewModel.setState(
        new HighlightTextViewModelState(
            false,
            error == null ? "Could not highlight the text." : error,
            null,
            Collections.emptyList(),
            0,
            0,
            0,
            ""));
  }
}
