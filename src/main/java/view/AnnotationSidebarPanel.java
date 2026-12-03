package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.function.Consumer;
import javax.swing.ButtonGroup;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;

/** Right-hand sidebar containing the annotation editor and the reference-lookup panel. */
public final class AnnotationSidebarPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  private static final int EDITOR_ROWS = 5;
  private static final int EDITOR_COLUMNS = 24;

  private final JTabbedPane tabs = new JTabbedPane();
  private final DefaultListModel<String> annotationListModel = new DefaultListModel<>();
  private final JTextArea annotationEditor = new JTextArea(EDITOR_ROWS, EDITOR_COLUMNS);
  private final JRadioButton textKind = new JRadioButton("Text", true);
  private final JRadioButton latexKind = new JRadioButton("LaTeX");

  /**
   * Builds the sidebar.
   *
   * @param statusSink callback used to report placeholder actions to the status bar
   */
  public AnnotationSidebarPanel(final Consumer<String> statusSink) {
    setLayout(new BorderLayout());
    tabs.addTab("Annotations", buildAnnotationTab(statusSink));
    tabs.addTab("Reference lookup", buildLookupTab(statusSink));
    add(tabs, BorderLayout.CENTER);
  }

  private JPanel buildAnnotationTab(final Consumer<String> statusSink) {
    final JPanel tab = new JPanel(new BorderLayout());

    final JPanel kindGroup = new JPanel(new FlowLayout(FlowLayout.LEFT));
    final ButtonGroup group = new ButtonGroup();
    group.add(textKind);
    group.add(latexKind);
    kindGroup.add(textKind);
    kindGroup.add(latexKind);
    tab.add(kindGroup, BorderLayout.NORTH);

    tab.add(new JScrollPane(annotationEditor), BorderLayout.CENTER);

    final JPanel footer = new JPanel(new BorderLayout());
    final JButton addButton = new JButton("Add annotation");
    addButton.addActionListener(
        event -> {
          final String content = annotationEditor.getText().trim();
          if (content.isEmpty()) {
            statusSink.accept("[wireframe] Type a note before adding an annotation");
            return;
          }
          final String kind = latexKind.isSelected() ? "LaTeX" : "Text";
          annotationListModel.addElement(kind + ": " + content);
          annotationEditor.setText("");
          statusSink.accept("[wireframe] Added a " + kind + " annotation (not yet persisted)");
        });
    footer.add(addButton, BorderLayout.NORTH);
    footer.add(new JScrollPane(new JList<>(annotationListModel)), BorderLayout.CENTER);
    tab.add(footer, BorderLayout.SOUTH);
    return tab;
  }

  private JPanel buildLookupTab(final Consumer<String> statusSink) {
    final JPanel tab = new JPanel(new BorderLayout());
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

  /** Switches the sidebar to the reference-lookup tab. */
  public void showLookupTab() {
    tabs.setSelectedIndex(1);
  }
}
