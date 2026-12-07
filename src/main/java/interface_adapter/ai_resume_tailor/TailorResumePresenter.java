package interface_adapter.ai_resume_tailor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.ai_resume_tailor.TailorResumeOutputBoundary;
import use_case.ai_resume_tailor.TailorResumeOutputData;
import use_case.ai_resume_tailor.TailorResumeSuggestion;

/** Converts AI resume tailoring outcomes into presentation state. */
public final class TailorResumePresenter implements TailorResumeOutputBoundary {

  private final TailorResumeViewModel viewModel;
  private final Executor uiExecutor;

  /**
   * Constructs the AI resume tailoring presenter.
   *
   * @param viewModel the observable presentation state
   * @param uiExecutor executor used to publish UI updates
   */
  public TailorResumePresenter(
      TailorResumeViewModel viewModel, Executor uiExecutor) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.uiExecutor = Objects.requireNonNull(uiExecutor);
  }

  @Override
  public void prepareSuccessView(TailorResumeOutputData outputData) {
    TailorResumeAnalysis analysis = outputData.getAnalysis();

    List<TailorResumeState.Suggestion> suggestions = new ArrayList<>();

    for (TailorResumeSuggestion suggestion : analysis.getSuggestions()) {
      suggestions.add(
          new TailorResumeState.Suggestion(
              suggestion.getOriginalText(),
              suggestion.getSuggestedText(),
              suggestion.getExplanation()));
    }

    TailorResumeState.Result result =
        new TailorResumeState.Result(
            outputData.getPostingTitle(),
            outputData.getResumeName(),
            analysis.getMatchedSkills(),
            analysis.getMissingSkills(),
            suggestions);

    TailorResumeState state =
        new TailorResumeState(
            result,
            "AI resume analysis complete.",
            false,
            false);

    uiExecutor.execute(() -> viewModel.setState(state));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    TailorResumeState state =
        new TailorResumeState(
            null,
            errorMessage,
            false,
            true);

    uiExecutor.execute(() -> viewModel.setState(state));
  }
}