package view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Top-level window that lays out the wireframe: a toolbar on top, a card-switched
 * dashboard/viewer in the centre, the annotation and reference-lookup sidebar on the
 * right, and a status bar at the bottom.
 *
 * <p>All buttons currently use view-only placeholder behavior. Real controllers and use
 * cases are wired in during later milestones without changing the layout.
 */
public final class MainFrame extends JFrame implements ToolbarPanel.Actions {
  private static final long serialVersionUID = 1L;
  private static final int WINDOW_WIDTH = 1100;
  private static final int WINDOW_HEIGHT = 720;
  private static final int SIDEBAR_WIDTH = 320;
  private static final String DASHBOARD_CARD = "dashboard";
  private static final String VIEWER_CARD = "viewer";
  /** Placeholder page count until a real PDF reports its page count. */
  private static final int PLACEHOLDER_PAGE_COUNT = 10;

  private final CardLayout cardLayout = new CardLayout();
  private final JPanel cardPanel = new JPanel(cardLayout);
  private final ViewerPanel viewerPanel = new ViewerPanel();
  private final AnnotationSidebarPanel sidebarPanel =
      new AnnotationSidebarPanel(this::setStatus);
  private final ToolbarPanel toolbarPanel = new ToolbarPanel(this);
  private final JLabel statusLabel = new JLabel("Ready");
  private int currentPage = 1;

  /** Creates the application window with placeholder content. */
  public MainFrame() {
    super("Note Annotator");
    buildUi();
  }

  private void buildUi() {
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(toolbarPanel, BorderLayout.NORTH);

    cardPanel.add(new DashboardPanel(this::openViewer), DASHBOARD_CARD);
    cardPanel.add(viewerPanel, VIEWER_CARD);
    add(cardPanel, BorderLayout.CENTER);

    sidebarPanel.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
    add(sidebarPanel, BorderLayout.EAST);
    add(statusLabel, BorderLayout.SOUTH);

    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationByPlatform(true);
    updatePageLabel();
  }

  private void openViewer() {
    currentPage = 1;
    viewerPanel.getPdfPanel().setPage(currentPage);
    updatePageLabel();
    cardLayout.show(cardPanel, VIEWER_CARD);
    setStatus("Opened a PDF (wireframe placeholder; page rendering comes later)");
  }

  private void showDashboard() {
    cardLayout.show(cardPanel, DASHBOARD_CARD);
  }

  private void updatePageLabel() {
    toolbarPanel.setPageLabel("Page " + currentPage + " / " + PLACEHOLDER_PAGE_COUNT);
  }

  private void setStatus(final String message) {
    statusLabel.setText(message);
  }

  @Override
  public void onImportPdf() {
    openViewer();
  }

  @Override
  public void onSave() {
    setStatus("[wireframe] Save will call the save-document use case");
  }

  @Override
  public void onShowDashboard() {
    showDashboard();
    setStatus("[wireframe] Back to the saved-documents dashboard");
  }

  @Override
  public void onPreviousPage() {
    if (currentPage > 1) {
      currentPage--;
      viewerPanel.getPdfPanel().setPage(currentPage);
      updatePageLabel();
    }
  }

  @Override
  public void onNextPage() {
    if (currentPage < PLACEHOLDER_PAGE_COUNT) {
      currentPage++;
      viewerPanel.getPdfPanel().setPage(currentPage);
      updatePageLabel();
    }
  }

  @Override
  public void onZoomIn() {
    setStatus("[wireframe] Zoom in will scale the rendered PDF page");
  }

  @Override
  public void onZoomOut() {
    setStatus("[wireframe] Zoom out will scale the rendered PDF page");
  }

  @Override
  public void onToggleAnnotations() {
    setStatus("[wireframe] Show/hide annotations will toggle the overlay");
  }

  @Override
  public void onDetectReferences() {
    sidebarPanel.showLookupTab();
    setStatus("[wireframe] Detect references will extract lemma/footnote/citation markers");
  }

  @Override
  public void onLookupReference() {
    sidebarPanel.showLookupTab();
    setStatus("[wireframe] Look up will call the external reference API");
  }
}
