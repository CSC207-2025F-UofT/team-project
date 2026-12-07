package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

/** Right-hand sidebar containing the annotation editor and the reference-lookup panel. */
public final class AnnotationSidebarPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int EDITOR_ROWS = 5;
  private static final int EDITOR_COLUMNS = 24;
  private static final int EDITOR_MARGIN = 8;

  private static final class AnnotationEntry {
    private final String id;
    private final String text;

    AnnotationEntry(final String annotationId, final String displayText) {
      this.id = annotationId;
      this.text = displayText;
    }

    @Override
    public String toString() {
      return text;
    }
  }

  /** Receives a request to add an annotation with the entered content. */
  public interface AddRequestListener {
    /**
     * Called when the user confirms an annotation.
     *
     * @param content the entered text or LaTeX content
     * @param latex true if the content is LaTeX, false for plain text
     */
    void onAddAnnotationRequested(String content, boolean latex);
  }

  private final JTabbedPane tabs = new JTabbedPane();
  private final DefaultListModel<AnnotationEntry> annotationListModel = new DefaultListModel<>();
  private final JList<AnnotationEntry> annotationList = new JList<>(annotationListModel);
  private final JTextArea annotationEditor = new JTextArea(EDITOR_ROWS, EDITOR_COLUMNS);
  private final JRadioButton textKind = new JRadioButton("Text", true);
  private final JRadioButton latexKind = new JRadioButton("LaTeX");
  private final Consumer<String> statusSink;
  private final AddRequestListener addRequestListener;
  private final Consumer<String> deleteRequestListener;

  /**
   * Builds the sidebar backed by a real annotation request listener.
   *
   * @param statusSink callback used to report placeholder actions to the status bar
   * @param listener callback that forwards add requests to the annotation controller
   */
  public AnnotationSidebarPanel(
      final Consumer<String> statusSink, final AddRequestListener listener) {
    this(statusSink, listener, annotationId -> { });
  }

  /** Builds the sidebar with add and delete callbacks. */
  public AnnotationSidebarPanel(
      final Consumer<String> statusSink,
      final AddRequestListener listener,
      final Consumer<String> deleteListener) {
    this.statusSink = statusSink;
    this.addRequestListener = listener;
    this.deleteRequestListener = deleteListener;
    setLayout(new BorderLayout());
    setBackground(UiStyle.PANEL_BACKGROUND);
    setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, UiStyle.BORDER));
    tabs.addTab("Annotations", buildAnnotationTab());
    tabs.addTab("Reference lookup", buildLookupTab());
    add(tabs, BorderLayout.CENTER);
  }

  /**
   * Builds a standalone sidebar with no backend; add requests update the local list only.
   *
   * @param statusSink callback used to report placeholder actions to the status bar
   */
  public AnnotationSidebarPanel(final Consumer<String> statusSink) {
    this(statusSink, null);
  }

  private JPanel buildAnnotationTab() {
    final JPanel tab = new JPanel(new BorderLayout());
    tab.setBackground(UiStyle.PANEL_BACKGROUND);

    final JPanel kindGroup = new JPanel(new FlowLayout(FlowLayout.LEFT));
    kindGroup.setBackground(UiStyle.PANEL_BACKGROUND);
    final ButtonGroup group = new ButtonGroup();
    group.add(textKind);
    group.add(latexKind);
    kindGroup.add(textKind);
    kindGroup.add(latexKind);
    tab.add(kindGroup, BorderLayout.NORTH);

    tab.add(new JScrollPane(annotationEditor), BorderLayout.CENTER);
    annotationEditor.setMargin(
      new java.awt.Insets(EDITOR_MARGIN, EDITOR_MARGIN, EDITOR_MARGIN, EDITOR_MARGIN));

    final JPanel footer = new JPanel(new BorderLayout());
    footer.setBackground(UiStyle.PANEL_BACKGROUND);
    final JButton addButton = new JButton("Add annotation");
    UiStyle.styleButton(addButton);
    addButton.addActionListener(event -> handleAdd());
    footer.add(addButton, BorderLayout.NORTH);
    final JScrollPane savedNotes = new JScrollPane(annotationList);
    savedNotes.getViewport().setBackground(UiStyle.SURFACE);
    footer.add(savedNotes, BorderLayout.CENTER);
    annotationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    final JButton deleteButton = new JButton("Delete selected");
    UiStyle.styleButton(deleteButton);
    deleteButton.setEnabled(false);
    annotationList.addListSelectionListener(
      event -> deleteButton.setEnabled(annotationList.getSelectedValue() != null));
    deleteButton.addActionListener(event -> deleteSelectedAnnotation());
    final JPanel deleteActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
    deleteActions.setBackground(UiStyle.PANEL_BACKGROUND);
    deleteActions.add(deleteButton);
    footer.add(deleteActions, BorderLayout.SOUTH);
    tab.add(footer, BorderLayout.SOUTH);
    return tab;
  }

  private JPanel buildLookupTab() {
    final JPanel tab = new JPanel(new BorderLayout());
    tab.setBackground(UiStyle.PANEL_BACKGROUND);
    final DefaultListModel<String> markers = new DefaultListModel<>();
    markers.addElement("Lemma 3.2");
    markers.addElement("Footnote 4");
    markers.addElement("[12] citation");
    final JList<String> markerList = new JList<>(markers);
    tab.add(new JScrollPane(markerList), BorderLayout.NORTH);

    final JTextArea result = new JTextArea(EDITOR_ROWS, EDITOR_COLUMNS);
    result.setEditable(false);
    result.setText("Select a marker and click Look up; the API explanation appears here.");
    tab.add(new JScrollPane(result), BorderLayout.CENTER);

    final JButton lookupButton = new JButton("Look up");
    UiStyle.styleButton(lookupButton);
    lookupButton.addActionListener(
        event -> {
          final String selected = markerList.getSelectedValue();
          if (selected == null) {
            statusSink.accept("[wireframe] Select a reference marker first");
          } else {
            statusSink.accept("[wireframe] Looking up \"" + selected + "\" via the API");
          }
        });
    tab.add(lookupButton, BorderLayout.SOUTH);
    return tab;
  }

  private void handleAdd() {
    final String content = annotationEditor.getText().trim();
    if (content.isEmpty()) {
      statusSink.accept("[wireframe] Type a note before adding an annotation");
      return;
    }
    final boolean latex = latexKind.isSelected();
    if (addRequestListener != null) {
      addRequestListener.onAddAnnotationRequested(content, latex);
    } else {
      addSavedEntry(null, (latex ? "LaTeX: " : "Text: ") + content);
      annotationEditor.setText("");
      statusSink.accept("[wireframe] Added an annotation (backend not wired)");
    }
  }

  /**
   * Appends a successfully saved annotation to the display list.
   *
   * @param annotationId persisted ID, or null for a standalone preview entry
   * @param displayText the text to show in the list
   */
  public void addSavedEntry(final String annotationId, final String displayText) {
    annotationListModel.addElement(new AnnotationEntry(annotationId, displayText));
  }

  /** Removes the list entry with the supplied persisted ID. */
  public void removeSavedEntry(final String annotationId) {
    for (int index = 0; index < annotationListModel.size(); index++) {
      if (annotationId.equals(annotationListModel.get(index).id)) {
        annotationListModel.remove(index);
        break;
      }
    }
  }

  private void deleteSelectedAnnotation() {
    final AnnotationEntry selected = annotationList.getSelectedValue();
    if (selected == null || selected.id == null) {
      statusSink.accept("Select a saved annotation to delete.");
      return;
    }
    deleteRequestListener.accept(selected.id);
  }

  /** Empties the list of saved annotations, for example when another document opens. */
  public void clearSavedEntries() {
    annotationListModel.clear();
  }

  /** Clears the annotation editor after a successful save. */
  public void clearEditor() {
    annotationEditor.setText("");
  }

  /** Switches the sidebar to the reference-lookup tab. */
  public void showLookupTab() {
    tabs.setSelectedIndex(1);
  }
}
