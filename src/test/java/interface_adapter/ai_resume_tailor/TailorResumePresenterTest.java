package interface_adapter.ai_resume_tailor;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.ai_resume_tailor.TailorResumeAnalysis;
import use_case.ai_resume_tailor.TailorResumeOutputData;
import use_case.ai_resume_tailor.TailorResumeSuggestion;

/** Unit tests for the AI resume tailoring presenter. */
class TailorResumePresenterTest {

  @Test
  void testSuccessfulAnalysis() {
    final TailorResumeViewModel viewModel = new TailorResumeViewModel();
    final TailorResumePresenter presenter =
        new TailorResumePresenter(viewModel, Runnable::run);

    final TailorResumeSuggestion suggestion =
        new TailorResumeSuggestion(
            "Built an application.",
            "Built a Java application.",
            "Highlights relevant Java experience.");

    final TailorResumeAnalysis analysis =
        new TailorResumeAnalysis(
            List.of("Java", "Git"),
            List.of("SQL"),
            List.of(suggestion));

    final TailorResumeOutputData output =
        new TailorResumeOutputData(
            "Software Engineering Intern",
            "My Resume",
            analysis);

    presenter.prepareSuccessView(output);

    final TailorResumeState state = viewModel.getState();

    Assertions.assertEquals(
        "AI resume analysis complete.", state.getMessage());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertFalse(state.isError());

    final TailorResumeState.Result result =
        state.getResult().orElseThrow();

    Assertions.assertEquals(
        "Software Engineering Intern", result.getPostingTitle());
    Assertions.assertEquals("My Resume", result.getResumeName());
    Assertions.assertEquals(
        List.of("Java", "Git"), result.getMatchedSkills());
    Assertions.assertEquals(
        List.of("SQL"), result.getMissingSkills());
    Assertions.assertEquals(1, result.getSuggestions().size());

    final TailorResumeState.Suggestion displayed =
        result.getSuggestions().get(0);

    Assertions.assertEquals(
        "Built an application.", displayed.getOriginalText());
    Assertions.assertEquals(
        "Built a Java application.", displayed.getSuggestedText());
    Assertions.assertEquals(
        "Highlights relevant Java experience.",
        displayed.getExplanation());
  }

  @Test
  void testFailureClearsPreviousResult() {
    final TailorResumeViewModel viewModel = new TailorResumeViewModel();
    final TailorResumePresenter presenter =
        new TailorResumePresenter(viewModel, Runnable::run);

    final TailorResumeAnalysis analysis =
        new TailorResumeAnalysis(
            List.of("Java"),
            List.of("SQL"),
            List.of());

    presenter.prepareSuccessView(
        new TailorResumeOutputData(
            "Software Engineering Intern", "Resume", analysis));

    Assertions.assertTrue(viewModel.getState().getResult().isPresent());

    presenter.prepareFailView("AI service unavailable.");

    final TailorResumeState state = viewModel.getState();

    Assertions.assertTrue(state.getResult().isEmpty());
    Assertions.assertEquals(
        "AI service unavailable.", state.getMessage());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertTrue(state.isError());
  }

  @Test
  void testUsesInjectedExecutor() {
    final TailorResumeViewModel viewModel = new TailorResumeViewModel();
    final AtomicReference<Runnable> queued = new AtomicReference<>();

    final TailorResumePresenter presenter =
        new TailorResumePresenter(viewModel, queued::set);

    presenter.prepareFailView("Analysis failed.");

    // The executor has received the update, but has not run it yet.
    Assertions.assertNotNull(queued.get());
    Assertions.assertEquals(
        "Select a resume to begin.",
        viewModel.getState().getMessage());

    // Simulate the UI executor executing the queued update.
    queued.get().run();

    Assertions.assertEquals(
        "Analysis failed.", viewModel.getState().getMessage());
    Assertions.assertTrue(viewModel.getState().isError());
  }

  @Test
  void testRejectsNullDependencies() {
    final TailorResumeViewModel viewModel = new TailorResumeViewModel();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumePresenter(null, Runnable::run));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumePresenter(viewModel, null));
  }
}