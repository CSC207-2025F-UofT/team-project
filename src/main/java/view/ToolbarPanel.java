package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Top toolbar grouping the wireframe actions into document, navigation and reference groups. */
public final class ToolbarPanel extends JPanel {
  private static final long serialVersionUID = 1L;

  /** Callbacks invoked when the user activates a toolbar control. */
  public interface Actions {
    /** Called when the user asks to import a PDF. */
    default void onImportPdf() {}

    /** Called when the user asks to save the current document. */
    default void onSave() {}

    /** Called when the user asks to return to the dashboard. */
    default void onShowDashboard() {}

    /** Called when the user asks for the previous page. */
    default void onPreviousPage() {}

    /** Called when the user asks for the next page. */
    default void onNextPage() {}

    /** Called when the user asks to zoom in. */
    default void onZoomIn() {}

    /** Called when the user asks to zoom out. */
    default void onZoomOut() {}

    /** Called when the user toggles annotation visibility. */
    default void onToggleAnnotations() {}

    /** Called when the user asks to detect reference markers. */
    default void onDetectReferences() {}

    /** Called when the user asks to look up a reference. */
    default void onLookupReference() {}
  }

  private final JLabel pageLabel = new JLabel("Page 1 / -");

  /**
   * Builds the toolbar.
   *
   * @param actions the sink for toolbar events
   */
  public ToolbarPanel(final Actions actions) {
    setLayout(new BorderLayout());
    add(buildDocumentGroup(actions), BorderLayout.WEST);
    add(buildNavigationGroup(actions), BorderLayout.CENTER);
    add(buildReferenceGroup(actions), BorderLayout.EAST);
  }

  private JPanel buildDocumentGroup(final Actions actions) {
    final JPanel group = new JPanel(new FlowLayout(FlowLayout.LEFT));
    final JButton dashboard = new JButton("Dashboard");
    dashboard.addActionListener(event -> actions.onShowDashboard());
    final JButton importPdf = new JButton("Import PDF");
    importPdf.addActionListener(event -> actions.onImportPdf());
    final JButton save = new JButton("Save");
    save.addActionListener(event -> actions.onSave());
    group.add(dashboard);
    group.add(importPdf);
    group.add(save);
    return group;
  }

  private JPanel buildNavigationGroup(final Actions actions) {
    final JPanel group = new JPanel(new FlowLayout(FlowLayout.CENTER));
    final JButton previous = new JButton("< Prev");
    previous.addActionListener(event -> actions.onPreviousPage());
    final JButton next = new JButton("Next >");
    next.addActionListener(event -> actions.onNextPage());
    final JButton zoomOut = new JButton("Zoom -");
    zoomOut.addActionListener(event -> actions.onZoomOut());
    final JButton zoomIn = new JButton("Zoom +");
    zoomIn.addActionListener(event -> actions.onZoomIn());
    group.add(previous);
    group.add(pageLabel);
    group.add(next);
    group.add(zoomOut);
    group.add(zoomIn);
    return group;
  }

  private JPanel buildReferenceGroup(final Actions actions) {
    final JPanel group = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    final JButton toggle = new JButton("Show/Hide notes");
    toggle.addActionListener(event -> actions.onToggleAnnotations());
    final JButton detect = new JButton("Detect references");
    detect.addActionListener(event -> actions.onDetectReferences());
    final JButton lookup = new JButton("Look up");
    lookup.addActionListener(event -> actions.onLookupReference());
    group.add(toggle);
    group.add(detect);
    group.add(lookup);
    return group;
  }

  /**
   * Updates the page indicator.
   *
   * @param text the page indicator text
   */
  public void setPageLabel(final String text) {
    pageLabel.setText(text);
  }
}
