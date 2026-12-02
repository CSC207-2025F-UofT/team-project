package view;

import java.awt.BorderLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationControllerPosition;
import interface_adapter.add_annotation.AddAnnotationViewModelState;
import interface_adapter.add_annotation.AddAnnotationViewModel;

/**
 * Swing implementation of the annotation workspace view.
 */
public final class SwingView extends JFrame implements PropertyChangeListener {
  /** Serialization version. */
  private static final long serialVersionUID = 1L;
  /** Gap between the main view regions. */
  private static final int BORDER_GAP = 8;
  /** Gap between annotation editor components. */
  private static final int EDITOR_GAP = 4;
  /** Initial row count for the annotation editor. */
  private static final int INITIAL_TEXT_ROWS = 4;
  /** Initial column count for the annotation editor. */
  private static final int INITIAL_TEXT_COLUMNS = 30;
  /** Initial workspace width. */
  private static final int WINDOW_WIDTH = 900;
  /** Initial workspace height. */
  private static final int WINDOW_HEIGHT = 650;

  /** Controller receiving annotation actions. */
  private final AddAnnotationController controller;
  /** Editor for annotation LaTeX content. */
  private final JTextArea annotationText =
      new JTextArea(INITIAL_TEXT_ROWS, INITIAL_TEXT_COLUMNS);
  /** Current operation status label. */
  private final JLabel status = new JLabel("Ready");

  /**
   * Constructs the annotation workspace.
   *
  * @param annotationController the annotation controller
   * @param viewModel the annotation view model
   */
  public SwingView(
      final AddAnnotationController annotationController,
      final AddAnnotationViewModel viewModel) {
    super("PDF Annotation Workspace");
    this.controller = annotationController;
    viewModel.addPropertyChangeListener(this);
    buildUi();
  }

  private void buildUi() {
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setLayout(new BorderLayout(BORDER_GAP, BORDER_GAP));
    PdfPanel pdfPanel = new PdfPanel();
    add(pdfPanel, BorderLayout.CENTER);

    JPanel editor = new JPanel(new BorderLayout(EDITOR_GAP, EDITOR_GAP));
    editor.add(new JLabel("LaTeX annotation:"), BorderLayout.NORTH);
    editor.add(new JScrollPane(annotationText), BorderLayout.CENTER);
    JButton save = new JButton("Save annotation");
    save.addActionListener(
        event -> {
          controller.addAnnotation(
              "unsaved-document",
              pdfPanel.getPage(),
              new AddAnnotationControllerPosition(null, null, null, null),
              annotationText.getText(),
              "manual",
              null);
        });
    editor.add(save, BorderLayout.SOUTH);
    add(editor, BorderLayout.SOUTH);
    add(status, BorderLayout.NORTH);
    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationByPlatform(true);
  }

  @Override
  public void propertyChange(final PropertyChangeEvent event) {
    AddAnnotationViewModelState state = (AddAnnotationViewModelState) event.getNewValue();
    status.setText(state.getMessage());
    if (state.isSuccess()) {
      annotationText.setText("");
    }
  }
}
