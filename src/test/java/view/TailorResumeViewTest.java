package view;

import interface_adapter.ai_resume_tailor.TailorResumeState;
import interface_adapter.ai_resume_tailor.TailorResumeViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Swing tests for the AI resume tailoring interface. */
class TailorResumeViewTest {

  @Test
  void testAnalyzesSelectedResume() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeViewModel viewModel = new TailorResumeViewModel();
      final List<String> requestedIds = new ArrayList<>();

      final TailorResumeView view = new TailorResumeView(
          viewModel,
          "Software Engineering Intern",
          List.of(
              new TailorResumeView.ResumeChoice("resume-1", "Resume One"),
              new TailorResumeView.ResumeChoice("resume-2", "Resume Two")),
          requestedIds::add);

      final JComboBox<?> selector =
          components(view, JComboBox.class).get(0);

      Assertions.assertEquals(2, selector.getItemCount());
      Assertions.assertTrue(button(view, "Analyze Resume").isEnabled());

      selector.setSelectedIndex(1);
      button(view, "Analyze Resume").doClick();

      Assertions.assertEquals(List.of("resume-2"), requestedIds);
      Assertions.assertTrue(viewModel.getState().isLoading());
      Assertions.assertFalse(button(view, "Analyze Resume").isEnabled());
      Assertions.assertFalse(selector.isEnabled());
    });
  }

  @Test
  void testDisplaysAnalysisResults() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeViewModel viewModel = new TailorResumeViewModel();

      final TailorResumeView view = new TailorResumeView(
          viewModel,
          "Software Engineering Intern",
          List.of(
              new TailorResumeView.ResumeChoice("resume-1", "My Resume")),
          resumeId -> {});

      final TailorResumeState.Suggestion suggestion =
          new TailorResumeState.Suggestion(
              "Built an application.",
              "Built a Java application.",
              "Highlights relevant Java experience.");

      final TailorResumeState.Result result =
          new TailorResumeState.Result(
              "Software Engineering Intern",
              "My Resume",
              List.of("Java", "Git"),
              List.of("SQL"),
              List.of(suggestion));

      viewModel.setState(new TailorResumeState(
          result, "AI resume analysis complete.", false, false));

      final String displayed =
          components(view, JTextArea.class).get(0).getText();

      Assertions.assertTrue(displayed.contains("Java, Git"));
      Assertions.assertTrue(displayed.contains("SQL"));
      Assertions.assertTrue(displayed.contains("Built an application."));
      Assertions.assertTrue(displayed.contains("Built a Java application."));
      Assertions.assertTrue(
          displayed.contains("Highlights relevant Java experience."));

      Assertions.assertTrue(
          button(view, "Copy Suggestions").isEnabled());
      Assertions.assertTrue(
          button(view, "Analyze Resume").isEnabled());
    });
  }

  @Test
  void testFailureClearsResults() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeViewModel viewModel = new TailorResumeViewModel();

      final TailorResumeView view = new TailorResumeView(
          viewModel,
          "Software Engineering Intern",
          List.of(
              new TailorResumeView.ResumeChoice("resume-1", "My Resume")),
          resumeId -> {});

      final TailorResumeState.Result result =
          new TailorResumeState.Result(
              "Software Engineering Intern",
              "My Resume",
              List.of("Java"),
              List.of(),
              List.of());

      viewModel.setState(new TailorResumeState(
          result, "Analysis complete.", false, false));

      viewModel.setState(new TailorResumeState(
          null, "AI service unavailable.", false, true));

      Assertions.assertEquals(
          "",
          components(view, JTextArea.class).get(0).getText());

      Assertions.assertFalse(
          button(view, "Copy Suggestions").isEnabled());

      Assertions.assertTrue(
          components(view, JLabel.class).stream()
              .anyMatch(label ->
                  "AI service unavailable.".equals(label.getText())));
    });
  }

  @Test
  void testNoResumesDisablesAnalysis() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      final TailorResumeViewModel viewModel = new TailorResumeViewModel();
      final List<String> requestedIds = new ArrayList<>();

      final TailorResumeView view = new TailorResumeView(
          viewModel,
          "Software Engineering Intern",
          List.of(),
          requestedIds::add);

      Assertions.assertFalse(
          button(view, "Analyze Resume").isEnabled());

      Assertions.assertFalse(
          button(view, "Copy Suggestions").isEnabled());

      Assertions.assertTrue(
          components(view, JLabel.class).stream()
              .anyMatch(label ->
                  "Upload a resume in the Resumes tab first."
                      .equals(label.getText())));

      button(view, "Analyze Resume").doClick();

      Assertions.assertTrue(requestedIds.isEmpty());
    });
  }

  private static JButton button(Container root, String text) {
    return components(root, JButton.class).stream()
        .filter(candidate -> text.equals(candidate.getText()))
        .findFirst()
        .orElseThrow();
  }

  private static <T extends Component> List<T> components(
      Container root, Class<T> type) {

    final List<T> matches = new ArrayList<>();

    for (Component child : root.getComponents()) {
      if (type.isInstance(child)) {
        matches.add(type.cast(child));
      }

      if (child instanceof Container) {
        matches.addAll(components((Container) child, type));
      }
    }

    return matches;
  }
}