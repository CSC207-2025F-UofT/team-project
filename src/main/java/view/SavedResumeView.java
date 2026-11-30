package view;

import entity.Resume;
import interface_adapter.resume.SavedResumeState;
import interface_adapter.resume.SavedResumeViewModel;
import interface_adapter.resume.SavedResumeViewModelListener;
import interface_adapter.resume.delete_resume.DeleteResumeController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

/**
 * Home screen of the resume feature: a grid of saved resume cards
 * (thumbnail, name, date) with a "Resume Builder" button in the top-right.
 */
public class SavedResumeView extends JPanel
    implements ActionListener, SavedResumeViewModelListener {

  private static final String BUILDER_BUTTON_LABEL = "Resume Builder";
  private static final int CARD_WIDTH = 140;
  private static final int CARD_HEIGHT = 190;

  private final String viewName = "saved resumes";
  private final SavedResumeViewModel viewModel;

  private final DefaultListModel<Resume> resumeListModel =
      new DefaultListModel<>();

  private final JList<Resume> resumeList =
      new JList<>(resumeListModel);

  private final JLabel errorLabel = new JLabel();

  private final JButton builderButton;
  private final JButton viewButton;
  private final JButton deleteButton;

  private DeleteResumeController deleteResumeController;
  private Runnable onOpenBuilder;

  /**
   * Constructs the view.
   *
   * @param viewModel the view model backing this screen
   */
  public SavedResumeView(SavedResumeViewModel viewModel) {
    this.viewModel = viewModel;
    this.viewModel.addListener(this);

    this.builderButton = new JButton(BUILDER_BUTTON_LABEL);
    this.viewButton = new JButton(
        SavedResumeViewModel.VIEW_BUTTON_LABEL);
    this.deleteButton = new JButton(
        SavedResumeViewModel.DELETE_BUTTON_LABEL);

    // Header: title on the left, builder button on the right.
    JLabel title = new JLabel("Resume");
    title.setFont(new Font("Arial", Font.BOLD, 24));

    JPanel header = new JPanel(new BorderLayout());
    header.add(title, BorderLayout.WEST);
    header.add(builderButton, BorderLayout.EAST);

    // Card grid: a wrapping JList so cards flow to the next row.
    resumeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    resumeList.setLayoutOrientation(JList.HORIZONTAL_WRAP);
    resumeList.setVisibleRowCount(-1);
    resumeList.setFixedCellWidth(CARD_WIDTH);
    resumeList.setFixedCellHeight(CARD_HEIGHT);
    resumeList.setCellRenderer(new ResumeCardRenderer());
    resumeList.getAccessibleContext().setAccessibleName("Saved resumes");

    resumeList.addListSelectionListener(
        event -> updateButtonStates());
    resumeList.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent event) {
        if (event.getClickCount() == 2) {
          viewSelectedResume();
        }
      }
    });

    // Footer: actions for the selected card, then any error text.
    JPanel buttonPanel = new JPanel(
        new FlowLayout(FlowLayout.LEADING, 8, 0));
    buttonPanel.add(viewButton);
    buttonPanel.add(deleteButton);

    JPanel footer = new JPanel(new GridLayout(0, 1, 0, 6));
    footer.add(buttonPanel);
    footer.add(errorLabel);

    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    add(header, BorderLayout.NORTH);
    add(new JScrollPane(resumeList), BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);

    builderButton.addActionListener(this);
    viewButton.addActionListener(this);
    deleteButton.addActionListener(this);

    errorLabel.setForeground(new Color(160, 30, 30));
    updateButtonStates();
  }

  public void setDeleteResumeController(
      DeleteResumeController deleteResumeController) {
    this.deleteResumeController = deleteResumeController;
  }

  /**
   * Called when the user clicks "Resume Builder". Wired by the app layer.
   */
  public void setOnOpenBuilder(Runnable onOpenBuilder) {
    this.onOpenBuilder = onOpenBuilder;
  }

  @Override
  public void actionPerformed(ActionEvent event) {
    Object source = event.getSource();

    if (source == builderButton) {
      if (onOpenBuilder != null) {
        onOpenBuilder.run();
      }
    } else if (source == viewButton) {
      viewSelectedResume();
    } else if (source == deleteButton) {
      deleteSelectedResume();
    }
  }

  private void updateButtonStates() {
    boolean hasSelection = resumeList.getSelectedValue() != null;
    viewButton.setEnabled(hasSelection);
    deleteButton.setEnabled(hasSelection);
  }

  private void viewSelectedResume() {
    Resume selectedResume = resumeList.getSelectedValue();

    if (selectedResume == null) {
      errorLabel.setText("Please select a resume first.");
      return;
    }

    try {
      File pdfFile = File.createTempFile("resume-", ".pdf");
      pdfFile.deleteOnExit();
      Files.write(pdfFile.toPath(), selectedResume.getPdf());

      if (Desktop.isDesktopSupported()
          && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
        Desktop.getDesktop().open(pdfFile);
      } else {
        errorLabel.setText(
            "Opening PDFs is not supported on this computer.");
      }
    } catch (IOException exception) {
      errorLabel.setText("Could not open the selected PDF.");
    }
  }

  private void deleteSelectedResume() {
    Resume selectedResume = resumeList.getSelectedValue();

    if (selectedResume == null) {
      errorLabel.setText("Please select a resume first.");
      return;
    }

    if (deleteResumeController == null) {
      errorLabel.setText("Delete resume controller is not set.");
      return;
    }

    int confirmation = JOptionPane.showConfirmDialog(
        this,
        "Are you sure you want to delete this resume?",
        "Delete Resume",
        JOptionPane.YES_NO_OPTION
    );

    if (confirmation == JOptionPane.YES_OPTION) {
      deleteResumeController.deleteResume(selectedResume.getId());
    }
  }

  @Override
  public void stateChanged() {
    SavedResumeState state = viewModel.getState();

    resumeListModel.clear();

    List<Resume> resumes = state.getResumes();

    for (Resume resume : resumes) {
      resumeListModel.addElement(resume);
    }

    errorLabel.setText(state.getError());
    updateButtonStates();
  }

  public String getViewName() {
    return viewName;
  }

  /**
   * Draws one card: a thumbnail box with the name and date underneath.
   */
  private static final class ResumeCardRenderer extends JPanel
      implements ListCellRenderer<Resume> {

    private final JLabel thumbnail = new JLabel("PDF", SwingConstants.CENTER);
    private final JLabel nameLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel dateLabel = new JLabel("", SwingConstants.CENTER);

    ResumeCardRenderer() {
      super(new BorderLayout(0, 6));

      thumbnail.setOpaque(true);
      thumbnail.setBackground(Color.WHITE);
      thumbnail.setForeground(Color.GRAY);
      thumbnail.setBorder(BorderFactory.createLineBorder(Color.GRAY));
      thumbnail.setPreferredSize(new Dimension(CARD_WIDTH - 24, 110));

      JPanel text = new JPanel(new GridLayout(2, 1));
      text.setOpaque(false);
      text.add(nameLabel);
      text.add(dateLabel);

      add(thumbnail, BorderLayout.NORTH);
      add(text, BorderLayout.CENTER);
      setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    }

    @Override
    public Component getListCellRendererComponent(
        JList<? extends Resume> list,
        Resume resume,
        int index,
        boolean isSelected,
        boolean cellHasFocus) {

      nameLabel.setText(resume.getName());
      dateLabel.setText(String.valueOf(resume.getDate()));

      Color background = isSelected
          ? list.getSelectionBackground() : list.getBackground();
      Color foreground = isSelected
          ? list.getSelectionForeground() : list.getForeground();

      setBackground(background);
      nameLabel.setForeground(foreground);
      dateLabel.setForeground(foreground);

      return this;
    }
  }
}