package view;

import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationControllerPosition;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import interface_adapter.add_annotation.AddAnnotationViewModelState;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Top-level window that lays out the application: a toolbar on top, a card-switched
 * dashboard/viewer in the centre, the annotation and reference-lookup sidebar on the
 * right, and a status bar at the bottom.
 *
 * <p>When an {@link AddAnnotationController} is supplied, annotation actions run through
 * the real use case and are persisted; otherwise the window works as a standalone
 * wireframe preview.
 */
public final class MainFrame extends JFrame
    implements ToolbarPanel.Actions, PropertyChangeListener {
  private static final long serialVersionUID = 1L;
  private static final int WINDOW_WIDTH = 1100;
  private static final int WINDOW_HEIGHT = 720;
  private static final int SIDEBAR_WIDTH = 320;
  private static final String DASHBOARD_CARD = "dashboard";
  private static final String VIEWER_CARD = "viewer";
  /** Identifier of the default document used before PDF import is wired in. */
  private static final String DEFAULT_DOCUMENT_ID = "unsaved-document";
  /** Placeholder page count until a real PDF reports its page count. */
  private static final int PLACEHOLDER_PAGE_COUNT = 10;
  /** Entity-allowed kind for notes created by the user. */
  private static final String MANUAL_KIND = "manual";

  /** The most recent add request, kept so the success callback can place its marker. */
  private static final class PendingRequest {
    private final int page;
    private final double x;
    private final double y;
    private final String content;
    private final boolean latex;

    PendingRequest(
        final int pageNumber,
        final double normalizedX,
        final double normalizedY,
        final String text,
        final boolean isLatex) {
      this.page = pageNumber;
      this.x = normalizedX;
      this.y = normalizedY;
      this.content = text;
      this.latex = isLatex;
    }
  }

  private final CardLayout cardLayout = new CardLayout();
  private final JPanel cardPanel = new JPanel(cardLayout);
  private final ViewerPanel viewerPanel = new ViewerPanel();
  private final ToolbarPanel toolbarPanel = new ToolbarPanel(this);
  private final JLabel statusLabel = new JLabel("Ready");
  private final AddAnnotationController annotationController;
  private final String documentId;

  private AnnotationSidebarPanel sidebarPanel;
  private int currentPage = 1;
  private boolean annotationsVisible = true;
  private PendingRequest pendingRequest;

  /** Creates the standalone wireframe window without a backend. */
  public MainFrame() {
    this(null, null, DEFAULT_DOCUMENT_ID);
  }

  /**
   * Creates the window wired to the real annotation use case.
   *
   * @param controller the annotation controller, or {@code null} for a pure preview
   * @param viewModel the annotation view model to observe, or {@code null} for a preview
   * @param defaultDocumentId the document that new annotations belong to
   */
  public MainFrame(
      final AddAnnotationController controller,
      final AddAnnotationViewModel viewModel,
      final String defaultDocumentId) {
    super("Note Annotator");
    this.annotationController = controller;
    this.documentId = defaultDocumentId;
    if (viewModel != null) {
      viewModel.addPropertyChangeListener(this);
    }
    buildUi();
  }

  private void buildUi() {
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(toolbarPanel, BorderLayout.NORTH);

    cardPanel.add(new DashboardPanel(this::openViewer), DASHBOARD_CARD);
    cardPanel.add(viewerPanel, VIEWER_CARD);
    add(cardPanel, BorderLayout.CENTER);

    sidebarPanel = new AnnotationSidebarPanel(this::setStatus, this::requestAnnotation);
    sidebarPanel.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
    add(sidebarPanel, BorderLayout.EAST);
    add(statusLabel, BorderLayout.SOUTH);

    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationByPlatform(true);
    updatePageLabel();
  }

  private void requestAnnotation(final String content, final boolean latex) {
    if (annotationController == null) {
      setStatus("Annotation backend is not wired in this preview.");
      return;
    }
    final AnnotationOverlayPanel overlay = viewerPanel.getOverlay();
    if (!overlay.hasPendingPosition()) {
      setStatus("Click a position on the page first, then add your note.");
      return;
    }
    final Double x = overlay.getPendingX();
    final Double y = overlay.getPendingY();
    pendingRequest = new PendingRequest(currentPage, x, y, content, latex);
    final AddAnnotationControllerPosition position =
        new AddAnnotationControllerPosition(x, y, null, null);
    annotationController.addAnnotation(
        documentId, currentPage, position, content, MANUAL_KIND, null);
  }

  @Override
  public void propertyChange(final PropertyChangeEvent event) {
    final AddAnnotationViewModelState state =
        (AddAnnotationViewModelState) event.getNewValue();
    setStatus(state.getMessage());
    if (state.isSuccess() && pendingRequest != null) {
      final AnnotationOverlayPanel overlay = viewerPanel.getOverlay();
      overlay.addMarker(
          new AnnotationOverlayPanel.PlacedAnnotation(
              pendingRequest.page,
              pendingRequest.x,
              pendingRequest.y,
              pendingRequest.content,
              pendingRequest.latex));
      final String prefix = pendingRequest.latex ? "[LaTeX] " : "";
      sidebarPanel.addSavedEntry(prefix + pendingRequest.content);
      sidebarPanel.clearEditor();
      overlay.clearPendingPosition();
      pendingRequest = null;
    }
  }

  private void openViewer() {
    currentPage = 1;
    viewerPanel.getPdfPanel().setPage(currentPage);
    viewerPanel.getOverlay().setPage(currentPage);
    viewerPanel.getOverlay().clearPendingPosition();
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
    setStatus("Annotations are saved to SQLite as they are added; a document-level save comes later");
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
      syncPage();
    }
  }

  @Override
  public void onNextPage() {
    if (currentPage < PLACEHOLDER_PAGE_COUNT) {
      currentPage++;
      syncPage();
    }
  }

  private void syncPage() {
    viewerPanel.getPdfPanel().setPage(currentPage);
    final AnnotationOverlayPanel overlay = viewerPanel.getOverlay();
    overlay.setPage(currentPage);
    overlay.clearPendingPosition();
    updatePageLabel();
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
    annotationsVisible = !annotationsVisible;
    viewerPanel.getOverlay().setAnnotationsVisible(annotationsVisible);
    setStatus(annotationsVisible ? "Annotations shown" : "Annotations hidden");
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
