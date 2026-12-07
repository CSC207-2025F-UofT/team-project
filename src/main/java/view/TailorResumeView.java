package view;

import interface_adapter.ai_resume_tailor.TailorResumeState;
import interface_adapter.ai_resume_tailor.TailorResumeViewModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Swing interface for tailoring a resume to a shortlisted internship. */
public final class TailorResumeView extends JPanel {

  private final TailorResumeViewModel viewModel;
  private final JComboBox<ResumeChoice> resumeSelector = new JComboBox<>();
  private final JButton analyzeButton = new JButton("Analyze Resume");
  private final JButton copyButton = new JButton("Copy Suggestions");
  private final JLabel status = new JLabel();
  private final JTextArea results = new JTextArea();

  private String copyText = "";

  /**
   * Constructs the resume tailoring interface.
   *
   * @param viewModel the observable presentation model
   * @param postingTitle the selected internship title
   * @param resumes the available saved resumes
   * @param onAnalyze action accepting the selected resume ID
   */
  public TailorResumeView(
      TailorResumeViewModel viewModel,
      String postingTitle,
      List<ResumeChoice> resumes,
      Consumer<String> onAnalyze) {

    super(new BorderLayout(12, 12));

    this.viewModel = Objects.requireNonNull(viewModel);
    Objects.requireNonNull(postingTitle);
    Objects.requireNonNull(resumes);
    Objects.requireNonNull(onAnalyze);

    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

    JPanel header = new JPanel(new BorderLayout(0, 10));
    header.add(
        new JLabel("Internship: " + postingTitle),
        BorderLayout.NORTH);

    JPanel selector = new JPanel(new BorderLayout(8, 0));
    selector.add(new JLabel("Saved Resume:"), BorderLayout.WEST);

    for (ResumeChoice resume : resumes) {
      resumeSelector.addItem(Objects.requireNonNull(resume));
    }

    selector.add(resumeSelector, BorderLayout.CENTER);
    header.add(selector, BorderLayout.CENTER);
    header.add(status, BorderLayout.SOUTH);

    add(header, BorderLayout.NORTH);

    results.setEditable(false);
    results.setLineWrap(true);
    results.setWrapStyleWord(true);
    results.setRows(18);

    add(new JScrollPane(results), BorderLayout.CENTER);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
    actions.add(analyzeButton);
    actions.add(copyButton);
    add(actions, BorderLayout.SOUTH);

    analyzeButton.addActionListener(
        event -> {
          ResumeChoice selected =
              (ResumeChoice) resumeSelector.getSelectedItem();

          if (selected != null) {
            viewModel.setState(
                new TailorResumeState(
                    null, "Analyzing resume...", true, false));

            onAnalyze.accept(selected.getId());
          }
        });

    copyButton.addActionListener(
        event -> {
          if (!copyText.isEmpty()) {
            StringSelection selection = new StringSelection(copyText);
            Toolkit.getDefaultToolkit()
                .getSystemClipboard()
                .setContents(selection, null);

            status.setText("Suggestions copied to clipboard.");
          }
        });

    viewModel.addPropertyChangeListener(
        event -> {
          if (TailorResumeViewModel.STATE_PROPERTY.equals(
              event.getPropertyName())) {
            render(viewModel.getState());
          }
        });

    render(viewModel.getState());
  }

  private void render(TailorResumeState state) {
    status.setText(state.getMessage());

    boolean loading = state.isLoading();

    resumeSelector.setEnabled(!loading);
    analyzeButton.setEnabled(
        !loading && resumeSelector.getItemCount() > 0);

    copyText = "";
    copyButton.setEnabled(false);

    if (state.getResult().isPresent()) {
      TailorResumeState.Result result =
          state.getResult().orElseThrow();

      StringBuilder display = new StringBuilder();
      final StringBuilder suggestionsToCopy = new StringBuilder();

      display.append("Internship: ")
          .append(result.getPostingTitle())
          .append("\nResume: ")
          .append(result.getResumeName())
          .append("\n\n");

      display.append("MATCHED SKILLS\n");
      display.append(String.join(", ", result.getMatchedSkills()));

      display.append("\n\nMISSING SKILLS\n");
      display.append(String.join(", ", result.getMissingSkills()));

      display.append("\n\nSUGGESTED IMPROVEMENTS\n\n");

      int number = 1;

      for (TailorResumeState.Suggestion suggestion
          : result.getSuggestions()) {

        display.append(number++)
            .append(". Original:\n")
            .append(suggestion.getOriginalText())
            .append("\n\nSuggested:\n")
            .append(suggestion.getSuggestedText())
            .append("\n\nExplanation:\n")
            .append(suggestion.getExplanation())
            .append("\n\n");

        suggestionsToCopy.append(suggestion.getSuggestedText())
            .append("\n\n");
      }

      results.setText(display.toString());
      copyText = suggestionsToCopy.toString();
      copyButton.setEnabled(!copyText.isEmpty());
    } else {
      results.setText("");

      if (!loading && resumeSelector.getItemCount() == 0) {
        status.setText("Upload a resume in the Resumes tab first.");
      }
    }

    results.setCaretPosition(0);
  }

  /** A saved resume available for selection in the interface. */
  public static final class ResumeChoice {

    private final String id;
    private final String name;

    /**
     * Constructs a resume selection option.
     *
     * @param id the saved resume identifier
     * @param name the displayed resume name
     */
    public ResumeChoice(String id, String name) {
      this.id = Objects.requireNonNull(id);
      this.name = Objects.requireNonNull(name);
    }

    public String getId() {
      return id;
    }

    @Override
    public String toString() {
      return name;
    }
  }
}