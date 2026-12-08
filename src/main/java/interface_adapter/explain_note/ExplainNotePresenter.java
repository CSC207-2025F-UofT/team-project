package interface_adapter.explain_note;

import use_case.explain_note.ExplainNoteOutputBoundary;
import use_case.explain_note.ExplainNoteOutputData;

/** Writes explanation results into the view model. */
public final class ExplainNotePresenter implements ExplainNoteOutputBoundary {
  /** View model updated by this presenter. */
  private final ExplainNoteViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param explainNoteViewModel the view model
   */
  public ExplainNotePresenter(final ExplainNoteViewModel explainNoteViewModel) {
    this.viewModel = explainNoteViewModel;
  }

  @Override
  public void prepareExplanationView(final ExplainNoteOutputData outputData) {
    viewModel.showResult(
        new ExplainNoteViewModelState(
            outputData.getNoteText(),
            outputData.getExplanation(),
            outputData.getProvider()));
  }

  @Override
  public void prepareFailView(final String error) {
    viewModel.showError(error == null ? "Could not explain the annotation." : error);
  }
}
