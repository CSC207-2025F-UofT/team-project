package view;

import interface_adapter.resume.CompletedResumeState;
import interface_adapter.resume.CompletedResumeViewModel;
import interface_adapter.resume.CompletedResumeViewModelListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * View for a completed resume: info on the left, preview on the right,
 * Save button under the preview.
 */
public class CompletedResumeView extends JPanel
    implements ActionListener, CompletedResumeViewModelListener {

  private final String viewName = "completed resume";
  private final CompletedResumeViewModel viewModel;

  private final JLabel nameLabel = new JLabel();
  private final JLabel dateLabel = new JLabel();
  private final JLabel errorLabel = new JLabel();

  private final ResumePreviewPanel previewPanel =
      new ResumePreviewPanel("No resume to preview.");

  private final JButton viewButton;
  private final JButton saveButton;
  private final JButton backButton;

  private byte[] currentPdf;
  private Runnable onBack;
  private Runnable onSave;

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public CompletedResumeView(CompletedResumeViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.viewButton = new JButton(
        CompletedResumeViewModel.VIEW_BUTTON_LABEL);
    this.saveButton = new JButton(
        CompletedResumeViewModel.SAVE_BUTTON_LABEL);
    this.backButton = new JButton(
        CompletedResumeViewModel.BACK_BUTTON_LABEL);

    JLabel title = new JLabel(CompletedResumeViewModel.TITLE_LABEL);
    title.setFont(new Font("Arial", Font.BOLD, 24));

    // Left: the "info" area.
    JPanel informationPanel = new JPanel(new GridLayout(0, 1, 5, 5));
    informationPanel.add(nameLabel);
    informationPanel.add(dateLabel);

    JPanel infoWrapper = new JPanel(new BorderLayout());
    infoWrapper.add(informationPanel, BorderLayout.NORTH);

    JPanel leftButtons = new JPanel(
        new FlowLayout(FlowLayout.LEADING, 8, 0));
    leftButtons.add(backButton);
    leftButtons.add(viewButton);

    errorLabel.setForeground(new Color(160, 30, 30));

    JPanel leftFooter = new JPanel(new BorderLayout(0, 6));
    leftFooter.add(errorLabel, BorderLayout.NORTH);
    leftFooter.add(leftButtons, BorderLayout.CENTER);

    // Right: preview with Save underneath.
    JPanel saveRow = new JPanel(new FlowLayout(FlowLayout.TRAILING, 0, 0));
    saveRow.add(saveButton);

    JPanel rightPanel = new JPanel(new BorderLayout(0, 10));
    rightPanel.add(previewPanel, BorderLayout.CENTER);
    rightPanel.add(saveRow, BorderLayout.SOUTH);

    setLayout(new BorderLayout(16, 16));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(title, BorderLayout.NORTH);
    add(infoWrapper, BorderLayout.CENTER);
    add(rightPanel, BorderLayout.EAST);
    add(leftFooter, BorderLayout.SOUTH);

    viewButton.addActionListener(this);
    saveButton.addActionListener(this);
    backButton.addActionListener(this);
  }

  /**
   * Called when the user clicks "Back". Wired by the app layer.
   */
  public void setOnBack(Runnable onBack) {
    this.onBack = onBack;
  }

  /**
   * Called when the user clicks "Save Resume". Wired by the app layer.
   */
  public void setOnSave(Runnable onSave) {
    this.onSave = onSave;
  }

  @Override
  public void actionPerformed(ActionEvent event) {
    Object source = event.getSource();

    if (source == viewButton) {
      openPdf();
    } else if (source == saveButton) {
      if (onSave == null) {
        errorLabel.setText("Save is not connected yet.");
      } else {
        onSave.run();
      }
    } else if (source == backButton) {
      if (onBack != null) {
        onBack.run();
      }
    }
  }

  private void openPdf() {
    if (currentPdf == null || currentPdf.length == 0) {
      errorLabel.setText("No PDF is available to open.");
      return;
    }

    try {
      File pdfFile = File.createTempFile("resume-", ".pdf");
      pdfFile.deleteOnExit();
      Files.write(pdfFile.toPath(), currentPdf);

      if (Desktop.isDesktopSupported()
          && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
        Desktop.getDesktop().open(pdfFile);
      } else {
        errorLabel.setText(
            "Opening PDFs is not supported on this computer.");
      }
    } catch (IOException exception) {
      errorLabel.setText("Could not open the PDF.");
    }
  }

  @Override
  public void stateChanged() {
    CompletedResumeState state = viewModel.getState();

    String date = state.getDate() == null ? "" : state.getDate().toString();

    nameLabel.setText(CompletedResumeViewModel.NAME_LABEL + ": "
        + state.getName());
    dateLabel.setText(CompletedResumeViewModel.DATE_LABEL + ": " + date);

    previewPanel.setPreviewText(state.getName()
        + "\n\nClick \"" + CompletedResumeViewModel.VIEW_BUTTON_LABEL
        + "\" to open the full PDF.");

    currentPdf = state.getPdf();
    errorLabel.setText(state.getError());
  }

  public String getViewName() {
    return viewName;
  }
}