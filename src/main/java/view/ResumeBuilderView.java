package view;

import interface_adapter.resume.CertificationEntry;
import interface_adapter.resume.ContactInfo;
import interface_adapter.resume.EducationEntry;
import interface_adapter.resume.ExperienceEntry;
import interface_adapter.resume.ResumeBuilderState;
import interface_adapter.resume.ResumeBuilderViewModel;
import interface_adapter.resume.ResumeBuilderViewModelListener;
import interface_adapter.resume.ResumeDraft;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;

/**
 * The resume builder. The student fills in contact details, a summary, any number of experience,
 * education and certification entries, and skills; the right side shows the resume as it will
 * print. Generate Resume moves to the review screen without saving anything.
 */
public class ResumeBuilderView extends JPanel
    implements ActionListener, ResumeBuilderViewModelListener {

  static final String EMAIL_LABEL = "Email";
  static final String PHONE_LABEL = "Phone";
  static final String LOCATION_LABEL = "City, Province";
  static final String LINK_LABEL = "LinkedIn or website";
  static final String SUMMARY_LABEL = "Summary";
  static final String SKILLS_LABEL = "Skills";
  static final String ADD_EXPERIENCE_LABEL = "+ Add experience";
  static final String ADD_EDUCATION_LABEL = "+ Add education";
  static final String ADD_CERTIFICATION_LABEL = "+ Add certification";
  static final String[] EXPERIENCE_FIELDS = {
    "Job title", "Company", "Start date", "End date", "What you did (one per line)"
  };
  static final String[] EDUCATION_FIELDS = {
    "School or university", "Degree and major", "Start date", "End date"
  };
  static final String[] CERTIFICATION_FIELDS = {
    "Certification name", "Description", "Date earned", "Expiry date"
  };

  private static final String PREVIEW_PLACEHOLDER =
      "Your resume preview appears here as you fill in the form.";
  private static final Color HINT_COLOR = new Color(110, 110, 110);
  private static final Color ERROR_COLOR = new Color(160, 30, 30);
  private static final int PREVIEW_DELAY_MS = 350;
  private static final int MAX_LISTED_CHARACTERS = 8;

  private final String viewName = ResumeBuilderViewModel.VIEW_NAME;
  private final ResumeBuilderViewModel viewModel;

  private final JTextField fullNameField = new JTextField(18);
  private final JTextField emailField = new JTextField(18);
  private final JTextField phoneField = new JTextField(18);
  private final JTextField locationField = new JTextField(18);
  private final JTextField linkField = new JTextField(18);
  private final JTextArea summaryArea = new JTextArea(4, 30);
  private final JTextArea skillsArea = new JTextArea(3, 30);

  private final DocumentListener fieldListener = new FieldListener();
  private final ResumeEntryList experienceList = new ResumeEntryList(
      "Experience", EXPERIENCE_FIELDS, ADD_EXPERIENCE_LABEL, fieldListener, this::formChanged);
  private final ResumeEntryList educationList = new ResumeEntryList(
      "Education", EDUCATION_FIELDS, ADD_EDUCATION_LABEL, fieldListener, this::formChanged);
  private final ResumeEntryList certificationList = new ResumeEntryList(
      "Certification", CERTIFICATION_FIELDS, ADD_CERTIFICATION_LABEL, fieldListener,
      this::formChanged);

  private final ResumePreviewPanel previewPanel = new ResumePreviewPanel(PREVIEW_PLACEHOLDER);
  private final Timer previewTimer;
  private final JLabel errorLabel = new JLabel(" ");

  private final JButton generateButton;
  private final JButton importButton;
  private final JButton backButton;

  private BiConsumer<byte[], String> onGenerate;
  private BiConsumer<byte[], String> onImport;
  private Runnable onBack;
  private boolean loading;
  private boolean showingCharacterWarning;
  private Supplier<File> pdfChooser = this::choosePdf;
  private Function<ResumeDraft, byte[]> renderer = SimpleResumePdfRenderer::render;

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public ResumeBuilderView(ResumeBuilderViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.generateButton = new JButton(ResumeBuilderViewModel.GENERATE_BUTTON_LABEL);
    this.importButton = new JButton(ResumeBuilderViewModel.IMPORT_BUTTON_LABEL);
    this.backButton = new JButton(ResumeBuilderViewModel.BACK_BUTTON_LABEL);

    previewTimer = new Timer(PREVIEW_DELAY_MS, event -> refreshPreviewNow());
    previewTimer.setRepeats(false);

    JLabel title = new JLabel(ResumeBuilderViewModel.TITLE_LABEL);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
    JLabel subtitle = new JLabel("Fill in what applies to you. Only your full name is required.");
    subtitle.setForeground(HINT_COLOR);
    JPanel header = new JPanel(new BorderLayout(0, 4));
    header.add(title, BorderLayout.NORTH);
    header.add(subtitle, BorderLayout.SOUTH);

    FormPanel form = new FormPanel();
    form.addSection("Contact information", "How employers can reach you.", contactPanel());
    form.addSection(SUMMARY_LABEL, "Two or three sentences about who you are and what you want.",
        ResumeFormLayout.labeled("", summaryArea, SUMMARY_LABEL));
    form.addSection("Experience", "Jobs, internships, volunteering or projects.", experienceList);
    form.addSection("Education", "Most recent first.", educationList);
    form.addSection(SKILLS_LABEL + " (optional)", "Separate skills with commas or new lines.",
        ResumeFormLayout.labeled("", skillsArea, SKILLS_LABEL));
    form.addSection("Certifications (optional)", "Licenses, certificates or courses.",
        certificationList);
    form.finish();

    JScrollPane formScroll = new JScrollPane(form);
    formScroll.setBorder(BorderFactory.createEmptyBorder());
    formScroll.getVerticalScrollBar().setUnitIncrement(16);
    formScroll.setMinimumSize(new Dimension(360, 200));
    previewPanel.setMinimumSize(new Dimension(260, 200));

    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formScroll, previewPanel);
    split.setResizeWeight(0.55);
    split.setBorder(BorderFactory.createEmptyBorder());

    JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
    leftButtons.add(backButton);
    leftButtons.add(importButton);
    JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
    rightButtons.add(generateButton);
    JPanel buttonRow = new JPanel(new BorderLayout());
    buttonRow.add(leftButtons, BorderLayout.WEST);
    buttonRow.add(rightButtons, BorderLayout.EAST);

    errorLabel.setForeground(ERROR_COLOR);
    JPanel footer = new JPanel(new BorderLayout(0, 6));
    footer.add(errorLabel, BorderLayout.NORTH);
    footer.add(buttonRow, BorderLayout.CENTER);

    setLayout(new BorderLayout(12, 12));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(header, BorderLayout.NORTH);
    add(split, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    generateButton.addActionListener(this);
    importButton.addActionListener(this);
    backButton.addActionListener(this);
    for (JTextComponent field : List.of(
        fullNameField, emailField, phoneField, locationField, linkField, summaryArea,
        skillsArea)) {
      field.getDocument().addDocumentListener(fieldListener);
    }

    experienceList.addEntry(new String[0]);
    educationList.addEntry(new String[0]);
  }

  private JPanel contactPanel() {
    JPanel grid = new JPanel(new GridBagLayout());
    contactCell(grid, ResumeBuilderViewModel.FULL_NAME_LABEL + " *", fullNameField,
        ResumeBuilderViewModel.FULL_NAME_LABEL, 0, 0, 2);
    contactCell(grid, EMAIL_LABEL, emailField, EMAIL_LABEL, 0, 1, 1);
    contactCell(grid, PHONE_LABEL, phoneField, PHONE_LABEL, 1, 1, 1);
    contactCell(grid, LOCATION_LABEL, locationField, LOCATION_LABEL, 0, 2, 1);
    contactCell(grid, LINK_LABEL, linkField, LINK_LABEL, 1, 2, 1);
    return grid;
  }

  private static void contactCell(JPanel grid, String caption, JTextField field, String name,
      int column, int row, int width) {
    ResumeFormLayout.addCell(grid, ResumeFormLayout.labeled(caption, field, name), column, row,
        width);
  }

  /**
   * Wires what happens when Generate Resume produces a PDF. Set by the app layer.
   *
   * @param onGenerate receives the PDF and a suggested resume name
   */
  public void setOnGenerate(BiConsumer<byte[], String> onGenerate) {
    this.onGenerate = onGenerate;
  }

  /**
   * Wires what happens when the student picks a PDF to import. Set by the app layer.
   *
   * @param onImport receives the file's bytes and a suggested resume name
   */
  public void setOnImport(BiConsumer<byte[], String> onImport) {
    this.onImport = onImport;
  }

  /**
   * Wires the Back button. Set by the app layer.
   *
   * @param onBack runs when the student clicks Back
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
    } else if (source == backButton && onBack != null) {
      onBack.run();
    }
  }

  /** Reads the form, checks the required field and hands the generated PDF on for review. */
  void generateResume() {
    ResumeDraft draft = readDraft();
    storeDraft(draft);

    if (draft.getContact().getFullName().isEmpty()) {
      errorLabel.setText("Please enter your full name.");
      fullNameField.requestFocusInWindow();
      return;
    }
    List<String> unsupported = SimpleResumePdfRenderer.unsupportedCharacters(draft);
    if (!unsupported.isEmpty()) {
      showCharacterWarning(unsupported);
      return;
    }
    if (onGenerate == null) {
      errorLabel.setText("Generate is not connected yet.");
      return;
    }

    byte[] pdf;
    try {
      pdf = renderer.apply(draft);
    } catch (IllegalStateException exception) {
      errorLabel.setText("Could not build the resume PDF. Please try again.");
      return;
    }
    errorLabel.setText(" ");
    showingCharacterWarning = false;
    onGenerate.accept(pdf, draft.suggestedResumeName());
  }

  private void importResume() {
    if (onImport == null) {
      errorLabel.setText("Import is not connected yet.");
      return;
    }

    File selectedFile = pdfChooser.get();
    if (selectedFile == null) {
      return;
    }

    try {
      byte[] pdfBytes = Files.readAllBytes(selectedFile.toPath());
      errorLabel.setText(" ");
      onImport.accept(pdfBytes, selectedFile.getName().replaceFirst("(?i)\\.pdf$", ""));
    } catch (IOException exception) {
      errorLabel.setText("Could not read the selected PDF.");
    }
  }

  private File choosePdf() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setDialogTitle("Select a Resume PDF");
    boolean chosen = fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION;
    return chosen ? fileChooser.getSelectedFile() : null;
  }

  /** Replaces the file chooser; tests use this to pick a file or cancel. */
  void setPdfChooser(Supplier<File> pdfChooser) {
    this.pdfChooser = pdfChooser;
  }

  /** Replaces the PDF renderer; tests use this to simulate a rendering failure. */
  void setRenderer(Function<ResumeDraft, byte[]> renderer) {
    this.renderer = renderer;
  }

  /** Builds a draft from everything currently typed into the form. */
  ResumeDraft readDraft() {
    ContactInfo contact = new ContactInfo(fullNameField.getText(), emailField.getText(),
        phoneField.getText(), locationField.getText(), linkField.getText());
    List<ExperienceEntry> experience = experienceList.read(
        values -> new ExperienceEntry(values[0], values[1], values[2], values[3], values[4]));
    List<EducationEntry> education = educationList.read(
        values -> new EducationEntry(values[0], values[1], values[2], values[3]));
    List<CertificationEntry> certifications = certificationList.read(
        values -> new CertificationEntry(values[0], values[1], values[2], values[3]));
    return new ResumeDraft(contact, summaryArea.getText(), experience, education,
        skillsArea.getText(), certifications);
  }

  private void storeDraft(ResumeDraft draft) {
    ResumeBuilderState state = new ResumeBuilderState(viewModel.getState());
    state.setDraft(draft);
    viewModel.setState(state);
  }

  private void formChanged() {
    if (loading) {
      return;
    }
    storeDraft(readDraft());
    previewTimer.restart();
  }

  /** Redraws the preview immediately instead of waiting for typing to pause. */
  void refreshPreviewNow() {
    previewTimer.stop();
    ResumeDraft draft = readDraft();
    updateCharacterWarning(draft);
    if (draft.isBlank()) {
      previewPanel.setPreviewText(PREVIEW_PLACEHOLDER);
      return;
    }
    try {
      previewPanel.showPdf(renderer.apply(draft));
    } catch (IllegalStateException exception) {
      previewPanel.setPreviewText("The preview could not be drawn.");
    }
  }

  /**
   * Warns as soon as the form holds characters the PDF cannot draw, and clears the warning once
   * they are gone. Other errors in the label are left alone.
   */
  private void updateCharacterWarning(ResumeDraft draft) {
    List<String> unsupported = SimpleResumePdfRenderer.unsupportedCharacters(draft);
    if (!unsupported.isEmpty()) {
      showCharacterWarning(unsupported);
    } else if (showingCharacterWarning) {
      errorLabel.setText(" ");
      showingCharacterWarning = false;
    }
  }

  private void showCharacterWarning(List<String> unsupported) {
    errorLabel.setText(characterWarning(unsupported));
    showingCharacterWarning = true;
  }

  /** Builds the message naming characters the PDF cannot draw, for example Chinese letters. */
  static String characterWarning(List<String> unsupported) {
    List<String> listed = unsupported.subList(0, Math.min(unsupported.size(),
        MAX_LISTED_CHARACTERS));
    String more = unsupported.size() > listed.size() ? " and others" : "";
    return "These characters can't be shown in the PDF: " + String.join(" ", listed) + more
        + ". Please replace them, for example by writing your name in English letters.";
  }

  @Override
  public void stateChanged() {
    ResumeBuilderState state = viewModel.getState();
    errorLabel.setText(state.getError().isEmpty() ? " " : state.getError());
    showingCharacterWarning = false;
    if (state.getError().isEmpty()) {
      updateCharacterWarning(readDraft());
    }
    if (!sameContent(state.getDraft(), readDraft())) {
      loadDraft(state.getDraft());
      refreshPreviewNow();
    }
  }

  private static boolean sameContent(ResumeDraft first, ResumeDraft second) {
    return first.getContact().equals(second.getContact())
        && first.getSummary().equals(second.getSummary())
        && first.getSkills().equals(second.getSkills())
        && first.getFilledExperience().equals(second.getFilledExperience())
        && first.getFilledEducation().equals(second.getFilledEducation())
        && first.getFilledCertifications().equals(second.getFilledCertifications());
  }

  private void loadDraft(ResumeDraft draft) {
    loading = true;
    try {
      ContactInfo contact = draft.getContact();
      fullNameField.setText(contact.getFullName());
      emailField.setText(contact.getEmail());
      phoneField.setText(contact.getPhone());
      locationField.setText(contact.getLocation());
      linkField.setText(contact.getLink());
      summaryArea.setText(draft.getSummary());
      skillsArea.setText(draft.getSkills());

      experienceList.clear();
      for (ExperienceEntry entry : draft.getFilledExperience()) {
        experienceList.addEntry(fieldValues(entry.getPosition(), entry.getCompany(),
            entry.getStartDate(), entry.getEndDate(), entry.getHighlights()));
      }
      educationList.clear();
      for (EducationEntry entry : draft.getFilledEducation()) {
        educationList.addEntry(fieldValues(entry.getSchool(), entry.getProgram(),
            entry.getStartDate(), entry.getEndDate()));
      }
      certificationList.clear();
      for (CertificationEntry entry : draft.getFilledCertifications()) {
        certificationList.addEntry(fieldValues(entry.getName(), entry.getDescription(),
            entry.getStartDate(), entry.getEndDate()));
      }
      if (experienceList.count() == 0) {
        experienceList.addEntry(new String[0]);
      }
      if (educationList.count() == 0) {
        educationList.addEntry(new String[0]);
      }
    } finally {
      loading = false;
    }
  }

  private static String[] fieldValues(String... values) {
    return values;
  }

  public String getViewName() {
    return viewName;
  }

  /** Re-reads the form after every keystroke. */
  private final class FieldListener implements DocumentListener {
    @Override
    public void insertUpdate(DocumentEvent event) {
      formChanged();
    }

    @Override
    public void removeUpdate(DocumentEvent event) {
      formChanged();
    }

    @Override
    public void changedUpdate(DocumentEvent event) {
      formChanged();
    }
  }

  /** The scrolling form column: section after section, stretched to the visible width. */
  private static final class FormPanel extends JPanel implements Scrollable {
    private int row;

    FormPanel() {
      super(new GridBagLayout());
      setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
    }

    void addSection(String title, String hint, Component body) {
      JLabel heading = new JLabel(title);
      heading.setFont(heading.getFont().deriveFont(Font.BOLD, 15f));
      JLabel hintLabel = new JLabel(hint);
      hintLabel.setForeground(HINT_COLOR);
      JPanel top = new JPanel(new BorderLayout(0, 2));
      top.add(heading, BorderLayout.NORTH);
      top.add(hintLabel, BorderLayout.SOUTH);

      JPanel section = new JPanel(new BorderLayout(0, 8));
      section.setBorder(BorderFactory.createCompoundBorder(
          BorderFactory.createMatteBorder(row == 0 ? 0 : 1, 0, 0, 0, new Color(225, 225, 225)),
          BorderFactory.createEmptyBorder(row == 0 ? 0 : 14, 0, 14, 0)));
      section.add(top, BorderLayout.NORTH);
      section.add(body, BorderLayout.CENTER);

      GridBagConstraints constraints = new GridBagConstraints();
      constraints.gridx = 0;
      constraints.gridy = row++;
      constraints.weightx = 1;
      constraints.fill = GridBagConstraints.HORIZONTAL;
      constraints.anchor = GridBagConstraints.NORTHWEST;
      add(section, constraints);
    }

    void finish() {
      GridBagConstraints filler = new GridBagConstraints();
      filler.gridx = 0;
      filler.gridy = row++;
      filler.weighty = 1;
      add(new JPanel(), filler);
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
      return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
      return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
      return orientation == SwingConstants.VERTICAL ? visible.height : visible.width;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
      return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
      return false;
    }
  }
}
