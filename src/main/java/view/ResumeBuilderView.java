package view;

import interface_adapter.resume.ResumeBuilderState;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeBuilderViewModelListener;
import interface_adapter.resume.create_resume.CreateResumeController;
import interface_adapter.resume.import_resume.ImportResumeController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * View for building or importing a resume: form fields on the left,
 * live preview on the right, Generate button bottom-right.
 */
public class ResumeBuilderView extends JPanel
    implements ActionListener, ResumeBuilderViewModelListener {

  private static final String EXPERIENCE_LABEL = "Experience";
  private static final String EDUCATION_LABEL = "Education";
  private static final String SKILLS_LABEL = "Skills";
  private static final String BACK_BUTTON_LABEL = "Back";
  private static final String PREVIEW_PLACEHOLDER =
      "Your resume preview will appear here as you type.";

  private final String viewName = "resume builder";
  private final ResumeBuilderViewModel viewModel;

  private final JTextField nameInputField = new JTextField(20);
  private final JTextArea experienceArea = new JTextArea(6, 24);
  private final JTextArea educationArea = new JTextArea(4, 24);
  private final JTextArea skillsArea = new JTextArea(3, 24);

  private final ResumePreviewPanel previewPanel =
      new ResumePreviewPanel(PREVIEW_PLACEHOLDER);
  private final JLabel errorLabel = new JLabel();

  private final JButton generateButton;
  private final JButton importButton;
  private final JButton backButton;

  private CreateResumeController createResumeController;
  private ImportResumeController importResumeController;
  private Runnable onBack;

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public ResumeBuilderView(ResumeBuilderViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.generateButton = new JButton(
        ResumeBuilderViewModel.GENERATE_BUTTON_LABEL);
    this.importButton = new JButton(
        ResumeBuilderViewModel.IMPORT_BUTTON_LABEL);
    this.backButton = new JButton(BACK_BUTTON_LABEL);

    JLabel title = new JLabel(ResumeBuilderViewModel.TITLE_LABEL);
    title.setFont(new Font("Arial", Font.BOLD, 24));

    // Left: the form. Add more fields here later (the "..." in the sketch).
    JPanel form = new JPanel();
    form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
    addField(form, ResumeBuilderViewModel.NAME_LABEL, nameInputField);
    addField(form, EXPERIENCE_LABEL, wrapTextArea(experienceArea));
    addField(form, EDUCATION_LABEL, wrapTextArea(educationArea));
    addField(form, SKILLS_LABEL, wrapTextArea(skillsArea));

    JScrollPane formScroll = new JScrollPane(form);
    formScroll.setBorder(BorderFactory.createEmptyBorder());

    // Bottom: Back/Import on the left, Generate on the right.
    JPanel leftButtons = new JPanel(
        new FlowLayout(FlowLayout.LEADING, 8, 0));
    leftButtons.add(backButton);
    leftButtons.add(importButton);

    JPanel rightButtons = new JPanel(
        new FlowLayout(FlowLayout.TRAILING, 0, 0));
    rightButtons.add(generateButton);

    JPanel buttonRow = new JPanel(new BorderLayout());
    buttonRow.add(leftButtons, BorderLayout.WEST);
    buttonRow.add(rightButtons, BorderLayout.EAST);

    errorLabel.setForeground(new Color(160, 30, 30));

    JPanel footer = new JPanel(new BorderLayout(0, 6));
    footer.add(errorLabel, BorderLayout.NORTH);
    footer.add(buttonRow, BorderLayout.CENTER);

    setLayout(new BorderLayout(16, 16));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(title, BorderLayout.NORTH);
    add(formScroll, BorderLayout.CENTER);
    add(previewPanel, BorderLayout.EAST);
    add(footer, BorderLayout.SOUTH);

    generateButton.addActionListener(this);
    importButton.addActionListener(this);
    backButton.addActionListener(this);

    DocumentListener fieldListener = new DocumentListener() {
      @Override
      public void insertUpdate(DocumentEvent e) {
        updateFields();
      }

      @Override
      public void removeUpdate(DocumentEvent e) {
        updateFields();
      }

      @Override
      public void changedUpdate(DocumentEvent e) {
        updateFields();
      }
    };
    nameInputField.getDocument().addDocumentListener(fieldListener);
    experienceArea.getDocument().addDocumentListener(fieldListener);
    educationArea.getDocument().addDocumentListener(fieldListener);
    skillsArea.getDocument().addDocumentListener(fieldListener);
  }

  private static void addField(JPanel form, String labelText,
                               JComponent input) {
    JLabel label = new JLabel(labelText);
    label.setAlignmentX(Component.LEFT_ALIGNMENT);
    input.setAlignmentX(Component.LEFT_ALIGNMENT);

    form.add(label);
    form.add(javax.swing.Box.createVerticalStrut(4));
    form.add(input);
    form.add(javax.swing.Box.createVerticalStrut(14));

    // Let text fields stretch across the form but keep their height.
    Dimension preferred = input.getPreferredSize();
    input.setMaximumSize(new Dimension(Integer.MAX_VALUE, preferred.height));
  }

  private static JScrollPane wrapTextArea(JTextArea area) {
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    return new JScrollPane(area);
  }

  private void updateFields() {
    ResumeBuilderState state = viewModel.getState();
    state.setName(nameInputField.getText());
    state.setExperience(experienceArea.getText());
    state.setEducation(educationArea.getText());
    state.setSkills(skillsArea.getText());
    viewModel.setState(state);

    previewPanel.setPreviewText(buildPreviewText(state));
  }

  private String buildPreviewText(ResumeBuilderState state) {
    boolean empty = state.getName().trim().isEmpty()
        && state.getExperience().trim().isEmpty()
        && state.getEducation().trim().isEmpty()
        && state.getSkills().trim().isEmpty();

    if (empty) {
      return PREVIEW_PLACEHOLDER;
    }

    StringBuilder text = new StringBuilder();
    text.append(state.getName().trim().isEmpty()
        ? "Your Name" : state.getName().trim());
    text.append("\n");
    appendSection(text, EXPERIENCE_LABEL, state.getExperience());
    appendSection(text, EDUCATION_LABEL, state.getEducation());
    appendSection(text, SKILLS_LABEL, state.getSkills());
    return text.toString();
  }

  private void appendSection(StringBuilder text, String heading,
                             String content) {
    if (!content.trim().isEmpty()) {
      text.append("\n").append(heading.toUpperCase()).append("\n");
      text.append(content.trim()).append("\n");
    }
  }

  public void setCreateResumeController(
      CreateResumeController createResumeController) {
    this.createResumeController = createResumeController;
  }

  public void setImportResumeController(
      ImportResumeController importResumeController) {
    this.importResumeController = importResumeController;
  }

  /**
   * Called when the user clicks "Back". Wired by the app layer.
   */
  public void setOnBack(Runnable onBack) {
    this.onBack = onBack;
  }

  @Override
  public void actionPerformed(ActionEvent event) {
    Object source = event.getSource();

    if (source == generateButton) {
      generateResume();
    } else if (source == importButton) {
      importResume();
    } else if (source == backButton) {
      if (onBack != null) {
        onBack.run();
      }
    }
  }

  private void generateResume() {
    if (createResumeController == null) {
      errorLabel.setText("Create resume controller is not set.");
      return;
    }

    ResumeBuilderState state = viewModel.getState();

    if (state.getName().trim().isEmpty()) {
      errorLabel.setText("Please enter a resume name.");
      return;
    }

    errorLabel.setText("");

    // The Create Resume use case takes a finished PDF, so the view
    // turns the form fields into PDF bytes before calling it. Swap
    // SimpleResumePdfRenderer for a real template/PDF library later
    // without touching the controller or interactor.
    byte[] pdf = SimpleResumePdfRenderer.render(
        state.getName(), state.getExperience(),
        state.getEducation(), state.getSkills());

    // CreateResumePresenter reads the Completed screen's PDF from this
    // state's getPdf(), the same way the Import flow already does, so
    // it has to be stashed here before calling the controller.
    state.setPdf(pdf);
    viewModel.setState(state);

    createResumeController.createResume(state.getName(), pdf);
  }

  private void importResume() {
    if (importResumeController == null) {
      errorLabel.setText("Import resume controller is not set.");
      return;
    }

    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Select a Resume PDF");

    int result = fileChooser.showOpenDialog(this);

    if (result == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();

      try {
        byte[] pdfBytes = Files.readAllBytes(selectedFile.toPath());

        ResumeBuilderState state = viewModel.getState();
        state.setPdf(pdfBytes);

        if (state.getName().trim().isEmpty()) {
          String fileName = selectedFile.getName();
          state.setName(fileName.replaceFirst(
              "(?i)\\.pdf$", ""));
        }

        viewModel.setState(state);

        importResumeController.importResume(
            state.getName(), pdfBytes);
      } catch (IOException exception) {
        errorLabel.setText("Could not read the selected PDF.");
      }
    }
  }

  @Override
  public void stateChanged() {
    ResumeBuilderState state = viewModel.getState();

    errorLabel.setText(state.getError());

    setTextIfDifferent(nameInputField, state.getName());
    setTextIfDifferent(experienceArea, state.getExperience());
    setTextIfDifferent(educationArea, state.getEducation());
    setTextIfDifferent(skillsArea, state.getSkills());
  }

  private static void setTextIfDifferent(
      javax.swing.text.JTextComponent component, String text) {
    if (!component.getText().equals(text)) {
      component.setText(text);
    }
  }

  public String getViewName() {
    return viewName;
  }
}