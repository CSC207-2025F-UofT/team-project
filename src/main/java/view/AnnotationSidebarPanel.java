package view;

import interface_adapter.add_annotation.NoteDisplay;
import interface_adapter.add_annotation.NoteDisplayFormatter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.DefaultEditorKit;

/**
 * Right-hand sidebar containing the note editor and the reference-lookup panel.
 *
 * <p>Notes are plain text. The user adds math only on purpose, by right-clicking in the
 * editor and choosing Insert inline math (Ctrl+M) or Insert display math (Ctrl+Shift+M),
 * which puts the LaTeX delimiters {@code \( \)} or {@code \[ \]} around the selection or
 * at the caret. A live preview shows the note as it will appear on the page, and saved
 * notes are listed with their math drawn.
 */
public final class AnnotationSidebarPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int EDITOR_ROWS = 5;
  private static final int EDITOR_COLUMNS = 24;
  private static final int EDITOR_MARGIN = 8;
  /** Wrap width of the preview and of saved notes, in pixels. */
  private static final int NOTE_WRAP_WIDTH = 270;
  /** Padding around the preview and each saved note, in pixels. */
  private static final int CELL_PADDING = 4;
  /** Colour of problem messages under the preview. */
  private static final Color PROBLEM_COLOR = new Color(190, 30, 30);
  /** Opening delimiter of inline math. */
  private static final String INLINE_OPEN = "\\(";
  /** Closing delimiter of inline math. */
  private static final String INLINE_CLOSE = "\\)";
  /** Opening delimiter of display math. */
  private static final String DISPLAY_OPEN = "\\[";
  /** Closing delimiter of display math. */
  private static final String DISPLAY_CLOSE = "\\]";

  /** A saved note in the list: its persisted ID and its content. */
  private static final class AnnotationEntry {
    private final String id;
    private final String content;

    AnnotationEntry(final String annotationId, final String noteContent) {
      this.id = annotationId;
      this.content = noteContent;
    }

    @Override
    public String toString() {
      return content;
    }
  }

  /** Receives a request to add a note with the entered content. */
  public interface AddRequestListener {
    /**
     * Called when the user confirms a note.
     *
     * @param content the note, with any math between LaTeX delimiters
     */
    void onAddAnnotationRequested(String content);
  }

  private final JTabbedPane tabs = new JTabbedPane();
  private final DefaultListModel<AnnotationEntry> annotationListModel = new DefaultListModel<>();
  private final JList<AnnotationEntry> annotationList = new JList<>(annotationListModel);
  private final JTextArea annotationEditor = new JTextArea(EDITOR_ROWS, EDITOR_COLUMNS);
  private final NoteView preview = new NoteView();
  private final JLabel problemLabel = new JLabel(" ");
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
    tab.add(buildEditor(), BorderLayout.NORTH);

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
    annotationList.setCellRenderer(buildNoteRenderer());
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
    tab.add(footer, BorderLayout.CENTER);
    return tab;
  }

  /** Builds the note editor, its math menu and shortcuts, and the live preview. */
  private JPanel buildEditor() {
    annotationEditor.setMargin(
        new Insets(EDITOR_MARGIN, EDITOR_MARGIN, EDITOR_MARGIN, EDITOR_MARGIN));
    annotationEditor.setLineWrap(true);
    annotationEditor.setWrapStyleWord(true);
    final Action inlineMath = mathAction("Insert inline math", false);
    final Action displayMath = mathAction("Insert display math", true);
    bindShortcut(inlineMath);
    bindShortcut(displayMath);
    annotationEditor.setComponentPopupMenu(buildEditorMenu(inlineMath, displayMath));
    annotationEditor.getDocument().addDocumentListener(
        new DocumentListener() {
          @Override
          public void insertUpdate(final DocumentEvent event) {
            refreshPreview();
          }

          @Override
          public void removeUpdate(final DocumentEvent event) {
            refreshPreview();
          }

          @Override
          public void changedUpdate(final DocumentEvent event) {
            refreshPreview();
          }
        });

    final JLabel hint =
        new JLabel("<html>Right-click the note, or press Ctrl+M, to insert math.</html>");
    hint.setForeground(Color.GRAY);

    preview.setPlaceholder("The preview of your note appears here.");
    preview.setWrapWidth(NOTE_WRAP_WIDTH);
    preview.setFont(annotationEditor.getFont());
    preview.setBorder(BorderFactory.createEmptyBorder(CELL_PADDING, CELL_PADDING,
        CELL_PADDING, CELL_PADDING));
    final JScrollPane previewScroll = new JScrollPane(preview);
    previewScroll.setBorder(BorderFactory.createTitledBorder("Preview"));
    problemLabel.setForeground(PROBLEM_COLOR);

    final JPanel editor = new JPanel();
    editor.setLayout(new BoxLayout(editor, BoxLayout.Y_AXIS));
    editor.setBackground(UiStyle.PANEL_BACKGROUND);
    for (JComponent part : new JComponent[] {
        new JScrollPane(annotationEditor), hint, previewScroll, problemLabel}) {
      part.setAlignmentX(LEFT_ALIGNMENT);
      editor.add(part);
    }
    refreshPreview();
    return editor;
  }

  private JPopupMenu buildEditorMenu(final Action inlineMath, final Action displayMath) {
    final JPopupMenu menu = new JPopupMenu();
    menu.add(new DefaultEditorKit.CutAction()).setText("Cut");
    menu.add(new DefaultEditorKit.CopyAction()).setText("Copy");
    menu.add(new DefaultEditorKit.PasteAction()).setText("Paste");
    menu.addSeparator();
    menu.add(inlineMath);
    menu.add(displayMath);
    return menu;
  }

  private Action mathAction(final String name, final boolean display) {
    final int extraModifier = display ? InputEvent.SHIFT_DOWN_MASK : 0;
    final Action action =
        new AbstractAction(name) {
          private static final long serialVersionUID = 1L;

          @Override
          public void actionPerformed(final ActionEvent event) {
            insertMath(display);
          }
        };
    action.putValue(Action.ACCELERATOR_KEY, shortcut(extraModifier));
    return action;
  }

  private void bindShortcut(final Action action) {
    final String key = (String) action.getValue(Action.NAME);
    annotationEditor.getInputMap().put((KeyStroke) action.getValue(Action.ACCELERATOR_KEY), key);
    annotationEditor.getActionMap().put(key, action);
  }

  private static KeyStroke shortcut(final int extraModifier) {
    return KeyStroke.getKeyStroke(
        KeyEvent.VK_M, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx() | extraModifier);
  }

  /**
   * Wraps the selected text in math delimiters, or inserts empty delimiters at the caret
   * and puts the caret between them.
   */
  private void insertMath(final boolean display) {
    final String open = display ? DISPLAY_OPEN : INLINE_OPEN;
    final String close = display ? DISPLAY_CLOSE : INLINE_CLOSE;
    final String selected = annotationEditor.getSelectedText();
    final int start = annotationEditor.getSelectionStart();
    if (selected == null || selected.isEmpty()) {
      annotationEditor.replaceSelection(open + close);
      annotationEditor.setCaretPosition(start + open.length());
    } else {
      annotationEditor.replaceSelection(open + selected + close);
      annotationEditor.select(start + open.length(), start + open.length() + selected.length());
    }
    annotationEditor.requestFocusInWindow();
  }

  /** Redraws the preview and shows any problem with the note under it. */
  private void refreshPreview() {
    final NoteDisplay display = NoteDisplayFormatter.format(annotationEditor.getText().trim());
    preview.setNote(display);
    String problem = display.getProblem();
    if (problem == null && preview.getLatexProblem() != null) {
      problem = "LaTeX error: " + preview.getLatexProblem();
    }
    problemLabel.setText(problem == null ? " " : "<html>" + escapeHtml(problem) + "</html>");
  }

  /** Draws each saved note with its math, separated by a thin line. */
  private static ListCellRenderer<AnnotationEntry> buildNoteRenderer() {
    final NoteView cell = new NoteView();
    cell.setWrapWidth(NOTE_WRAP_WIDTH);
    cell.setOpaque(true);
    cell.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
        BorderFactory.createEmptyBorder(CELL_PADDING, CELL_PADDING, CELL_PADDING,
            CELL_PADDING)));
    return (owner, entry, index, selected, focused) -> {
      cell.setFont(owner.getFont());
      cell.setBackground(selected ? owner.getSelectionBackground() : owner.getBackground());
      cell.setForeground(selected ? owner.getSelectionForeground() : owner.getForeground());
      cell.setNote(NoteDisplayFormatter.format(entry.content));
      return cell;
    };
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
      statusSink.accept("Type a note before adding it.");
      return;
    }
    if (addRequestListener != null) {
      addRequestListener.onAddAnnotationRequested(content);
    } else {
      addSavedEntry(null, content);
      annotationEditor.setText("");
      statusSink.accept("[wireframe] Added an annotation (backend not wired)");
    }
  }

  /**
   * Appends a successfully saved note to the list, where its math is drawn.
   *
   * @param annotationId persisted ID, or null for a standalone preview entry
   * @param content the note, with any math between LaTeX delimiters
   */
  public void addSavedEntry(final String annotationId, final String content) {
    annotationListModel.addElement(new AnnotationEntry(annotationId, content));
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

  /** Shows the annotation tab and puts the caret in the note editor. */
  public void focusEditor() {
    tabs.setSelectedIndex(0);
    annotationEditor.requestFocusInWindow();
  }

  /** Switches the sidebar to the reference-lookup tab. */
  public void showLookupTab() {
    tabs.setSelectedIndex(1);
  }

  private static String escapeHtml(final String text) {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }
}
