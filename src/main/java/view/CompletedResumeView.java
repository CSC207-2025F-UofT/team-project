package view;

import interface_adapter.resume.CompletedResumeState;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.CompletedResumeViewModelListener;
import interface_adapter.resume.create_resume.CreateResumeController;
import interface_adapter.resume.import_resume.ImportResumeController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 * The review screen shown after Generate Resume or Import PDF. The resume exists only in memory
 * here: the student names it and clicks Save Resume to store it, or Back to keep editing.
 */
public class CompletedResumeView extends JPanel
    implements ActionListener, CompletedResumeViewModelListener {

  private static final Color HINT_COLOR = new Color(110, 110, 110);

  private final String viewName = CompletedResumeViewModel.VIEW_NAME;
  private final CompletedResumeViewModel viewModel;

  private final JTextField resumeNameField = new JTextField(24);
  private final JLabel errorLabel = new JLabel(" ");
  private final ResumePreviewPanel previewPanel = new ResumePreviewPanel("No resume to preview.");

  private final JButton viewButton;
  private final JButton saveButton;
  private final JButton backButton;

  private byte[] shownPdf;
  private CreateResumeController createResumeController;
  private ImportResumeController importResumeController;
  private Runnable onBack;
  private PdfOpener pdfOpener = new DesktopPdfOpener();

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public CompletedResumeView(CompletedResumeViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.viewButton = new JButton(CompletedResumeViewModel.VIEW_BUTTON_LABEL);
    this.saveButton = new JButton(CompletedResumeViewModel.SAVE_BUTTON_LABEL);
    this.backButton = new JButton(CompletedResumeViewModel.BACK_BUTTON_LABEL);

    JLabel title = new JLabel(CompletedResumeViewModel.TITLE_LABEL);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
    JLabel subtitle = new JLabel("Nothing is saved until you click "
        + CompletedResumeViewModel.SAVE_BUTTON_LABEL + ".");
    subtitle.setForeground(HINT_COLOR);
    JPanel header = new JPanel(new BorderLayout(0, 4));
    header.add(title, BorderLayout.NORTH);
    header.add(subtitle, BorderLayout.SOUTH);

    JLabel nameLabel = new JLabel(CompletedResumeViewModel.NAME_LABEL);
    nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
    nameLabel.setLabelFor(resumeNameField);
    resumeNameField.setName(CompletedResumeViewModel.NAME_LABEL);
    resumeNameField.setMaximumSize(
        new Dimension(Integer.MAX_VALUE, resumeNameField.getPreferredSize().height));
    JLabel nameHint = new JLabel(wrapped("A name only you see, to tell versions apart, "
        + "e.g. \"Software Intern - Fall 2026\"."));
    nameHint.setForeground(HINT_COLOR);
    errorLabel.setForeground(new Color(160, 30, 30));

    JPanel details = new JPanel();
    details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
    nameLabel.setAlignmentX(LEFT_ALIGNMENT);
    resumeNameField.setAlignmentX(LEFT_ALIGNMENT);
    nameHint.setAlignmentX(LEFT_ALIGNMENT);
    errorLabel.setAlignmentX(LEFT_ALIGNMENT);
    details.add(nameLabel);
    details.add(Box.createVerticalStrut(4));
    details.add(resumeNameField);
    details.add(Box.createVerticalStrut(4));
    details.add(nameHint);
    details.add(Box.createVerticalStrut(12));
    details.add(errorLabel);

    JPanel left = new JPanel(new BorderLayout());
    left.add(details, BorderLayout.NORTH);
    left.setPreferredSize(new Dimension(320, 100));

    JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
    leftButtons.add(backButton);
    leftButtons.add(viewButton);
    JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
    rightButtons.add(saveButton);
    JPanel footer = new JPanel(new BorderLayout());
    footer.add(leftButtons, BorderLayout.WEST);
    footer.add(rightButtons, BorderLayout.EAST);

    setLayout(new BorderLayout(16, 16));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(header, BorderLayout.NORTH);
    add(left, BorderLayout.WEST);
    add(previewPanel, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    viewButton.addActionListener(this);
    saveButton.addActionListener(this);
    backButton.addActionListener(this);
    resumeNameField.addActionListener(event -> save());
  }

  public void setCreateResumeController(CreateResumeController createResumeController) {
    this.createResumeController = createResumeController;
  }

  public void setImportResumeController(ImportResumeController importResumeController) {
    this.importResumeController = importResumeController;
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

    if (source == viewButton) {
      openPdf();
    } else if (source == saveButton) {
      save();
    } else if (source == backButton && onBack != null) {
      onBack.run();
    }
  }

  private void save() {
    CompletedResumeState state = new CompletedResumeState(viewModel.getState());
    byte[] pdf = state.getPdf();
    if (pdf == null || pdf.length == 0) {
      errorLabel.setText(wrapped("There is no resume to save. Go back and generate one."));
      return;
    }

    // Remember the typed name so it survives a failed save.
    state.setName(resumeNameField.getText());
    viewModel.setState(state);

    if (state.isImported()) {
      if (importResumeController == null) {
        errorLabel.setText("Import is not connected yet.");
        return;
      }
      importResumeController.importResume(resumeNameField.getText(), pdf);
    } else {
      if (createResumeController == null) {
        errorLabel.setText("Save is not connected yet.");
        return;
      }
      createResumeController.createResume(resumeNameField.getText(), pdf);
    }
  }

  private void openPdf() {
    byte[] pdf = viewModel.getState().getPdf();
    if (pdf == null || pdf.length == 0) {
      errorLabel.setText("No PDF is available to open.");
      return;
    }

    try {
      if (!pdfOpener.open(pdf)) {
        errorLabel.setText("Opening PDFs is not supported on this computer.");
      }
    } catch (IOException exception) {
      errorLabel.setText("Could not open the PDF.");
    }
  }

  /** Replaces how PDFs are opened; tests use this instead of the desktop viewer. */
  void setPdfOpener(PdfOpener pdfOpener) {
    this.pdfOpener = pdfOpener;
  }

  @Override
  public void stateChanged() {
    CompletedResumeState state = viewModel.getState();

    if (!resumeNameField.getText().equals(state.getName())) {
      resumeNameField.setText(state.getName());
    }

    byte[] pdf = state.getPdf();
    if (!Arrays.equals(pdf, shownPdf)) {
      shownPdf = pdf;
      if (pdf == null) {
        previewPanel.setPreviewText("No resume to preview.");
      } else {
        previewPanel.showPdf(pdf);
      }
    }

    String error = state.getError();
    errorLabel.setText(error == null || error.isEmpty() ? " " : wrapped(error));
  }

  /** Lets a label's text wrap within the left column instead of being cut off. */
  private static String wrapped(String text) {
    String escaped = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    return "<html><body style='width: 250px'>" + escaped + "</body></html>";
  }

  public String getViewName() {
    return viewName;
  }
}
