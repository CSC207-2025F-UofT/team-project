package interface_adapter.ai_resume_tailor;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Unit tests for the AI resume tailoring presentation state. */
class TailorResumeStateTest {

  @Test
  void testInitialState() {
    TailorResumeState state =
        new TailorResumeState(null, "Select a resume.", false, false);

    Assertions.assertTrue(state.getResult().isEmpty());
    Assertions.assertEquals("Select a resume.", state.getMessage());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertFalse(state.isError());
  }

  @Test
  void testLoadingState() {
    TailorResumeState state =
        new TailorResumeState(null, "Analyzing resume...", true, false);

    Assertions.assertTrue(state.getResult().isEmpty());
    Assertions.assertTrue(state.isLoading());
    Assertions.assertFalse(state.isError());
  }

  @Test
  void testErrorState() {
    TailorResumeState state =
        new TailorResumeState(null, "AI analysis failed.", false, true);

    Assertions.assertTrue(state.getResult().isEmpty());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertTrue(state.isError());
    Assertions.assertEquals("AI analysis failed.", state.getMessage());
  }

  @Test
  void testSuccessfulAnalysis() {
    TailorResumeState.Suggestion suggestion =
        new TailorResumeState.Suggestion(
            "Built an application.",
            "Built a Java application.",
            "Highlights relevant Java experience.");

    TailorResumeState.Result result =
        new TailorResumeState.Result(
            "Software Engineering Intern",
            "My Resume",
            List.of("Java", "Git"),
            List.of("SQL"),
            List.of(suggestion));

    TailorResumeState state =
        new TailorResumeState(result, "Analysis complete.", false, false);

    Assertions.assertTrue(state.getResult().isPresent());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertFalse(state.isError());

    TailorResumeState.Result displayed = state.getResult().orElseThrow();

    Assertions.assertEquals(
        "Software Engineering Intern", displayed.getPostingTitle());
    Assertions.assertEquals("My Resume", displayed.getResumeName());
    Assertions.assertEquals(
        List.of("Java", "Git"), displayed.getMatchedSkills());
    Assertions.assertEquals(
        List.of("SQL"), displayed.getMissingSkills());
    Assertions.assertEquals(1, displayed.getSuggestions().size());

    TailorResumeState.Suggestion displayedSuggestion =
        displayed.getSuggestions().get(0);

    Assertions.assertEquals(
        "Built an application.",
        displayedSuggestion.getOriginalText());
    Assertions.assertEquals(
        "Built a Java application.",
        displayedSuggestion.getSuggestedText());
    Assertions.assertEquals(
        "Highlights relevant Java experience.",
        displayedSuggestion.getExplanation());
  }

  @Test
  void testResultListsAreImmutable() {
    List<String> matched = new ArrayList<>(List.of("Java"));
    List<String> missing = new ArrayList<>(List.of("SQL"));
    List<TailorResumeState.Suggestion> suggestions = new ArrayList<>();

    final TailorResumeState.Result result =
        new TailorResumeState.Result(
            "Internship", "Resume", matched, missing, suggestions);

    matched.add("Python");
    missing.clear();
    suggestions.add(
        new TailorResumeState.Suggestion("Original", "Revised", "Reason"));

    Assertions.assertEquals(List.of("Java"), result.getMatchedSkills());
    Assertions.assertEquals(List.of("SQL"), result.getMissingSkills());
    Assertions.assertTrue(result.getSuggestions().isEmpty());

    Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> result.getMatchedSkills().add("Python"));

    Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> result.getMissingSkills().clear());

    Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> result.getSuggestions().clear());
  }

  @Test
  void testRejectsNullValues() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumeState(null, null, false, false));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumeState.Result(
            null, "Resume", List.of(), List.of(), List.of()));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new TailorResumeState.Suggestion(
            "Original", null, "Explanation"));
  }
}