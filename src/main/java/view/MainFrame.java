package view;

import entity.PdfDocument;
import interface_adapter.add_annotation.AddAnnotationController;
import interface_adapter.add_annotation.AddAnnotationControllerPosition;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import interface_adapter.add_annotation.AddAnnotationViewModelState;
import interface_adapter.delete_annotation.DeleteAnnotationController;
import interface_adapter.delete_annotation.DeleteAnnotationViewModel;
import interface_adapter.delete_annotation.DeleteAnnotationViewModelState;
import interface_adapter.explain_note.ExplainNoteController;
import interface_adapter.explain_note.ExplainNoteViewModel;
import interface_adapter.explain_note.ExplainNoteViewModelState;
import interface_adapter.highlight_text.HighlightTextController;
import interface_adapter.highlight_text.HighlightTextViewModel;
import interface_adapter.highlight_text.HighlightTextViewModelState;
import interface_adapter.import_pdf.ImportPdfController;
import interface_adapter.import_pdf.ImportPdfViewModel;
import interface_adapter.import_pdf.ImportPdfViewModelState;
import interface_adapter.load_annotations.LoadAnnotationsController;
import interface_adapter.load_annotations.LoadAnnotationsViewModel;
import interface_adapter.load_annotations.LoadAnnotationsViewModelState;
import interface_adapter.navigate_page.NavigatePageController;
import interface_adapter.navigate_page.NavigatePageControllerRequest;
import interface_adapter.navigate_page.NavigatePageViewModel;
import interface_adapter.navigate_page.NavigatePageViewModelState;
import interface_adapter.select_text.SelectTextController;
import interface_adapter.select_text.SelectTextViewModel;
import interface_adapter.select_text.TextLayerViewModelState;
import use_case.explain_note.ExplanationProvider;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GraphicsConfiguration;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Top-level window: a toolbar on top, a card-switched dashboard/viewer in the centre,
 * the annotation and reference-lookup sidebar on the right, and a status bar.
 *
 * <p>PDF work (importing, rendering, extracting text) is slow and PDFBox documents must
 * not be shared between threads, so all of it runs on one background "pdf-worker"
 * thread. Results come back through view models, whose listeners may therefore fire on
 * that thread; every listener here hops to the Swing event thread before touching the
 * UI. Any controller may be null, in which case the window is a standalone preview.
 */
public final class MainFrame extends JFrame
    implements ToolbarPanel.Actions, AnnotationOverlayPanel.SelectionGestures {
  private static final long serialVersionUID = 1L;
  private static final int WINDOW_WIDTH = 1280;
  private static final int WINDOW_HEIGHT = 820;
  private static final int SIDEBAR_WIDTH = 320;
  private static final String DASHBOARD_CARD = "dashboard";
  private static final String VIEWER_CARD = "viewer";
  private static final String APP_TITLE = "Note Annotator";
  /** Entity-allowed kind for notes created by the user. */
  private static final String MANUAL_KIND = "manual";
  /** Delay before re-fitting the page after the window stops resizing, in ms. */
  private static final int REFIT_DELAY_MS = 200;
  /** Viewport width change, in pixels, that triggers a re-fit. */
  private static final int REFIT_THRESHOLD = 4;

  /** The most recent add request, kept so the success callback can place its marker. */
  private static final class PendingRequest {
    private final int page;
    private final double pageX;
    private final double pageY;
    private final String content;

    PendingRequest(
        final int pageNumber,
        final double normalizedX,
        final double normalizedY,
        final String text) {
      this.page = pageNumber;
      this.pageX = normalizedX;
      this.pageY = normalizedY;
      this.content = text;
    }
  }

  private final CardLayout cardLayout = new CardLayout();
  private final JPanel cardPanel = new JPanel(cardLayout);
  private final ViewerPanel viewerPanel = new ViewerPanel();
  private final ToolbarPanel toolbarPanel = new ToolbarPanel(this);
  private final JLabel statusLabel = new JLabel("Ready");
  private final transient AddAnnotationController annotationController;
  private final transient DeleteAnnotationController deleteAnnotationController;
  private final transient ImportPdfController importController;
  private final transient LoadAnnotationsController loadAnnotationsController;
  private final transient NavigatePageController navigateController;
  private final transient SelectTextController selectTextController;
  /** Optional explanation controller, wired via configureExplanation. */
  private transient ExplainNoteController explainNoteController;
  /** Optional highlight controller, wired via configureHighlighting. */
  private transient HighlightTextController highlightTextController;
  private final List<PdfDocument> savedDocuments;

  /** Single thread that does all PDF work. */
  private final transient ExecutorService pdfWorker =
      Executors.newSingleThreadExecutor(
          runnable -> {
            final Thread thread = new Thread(runnable, "pdf-worker");
            thread.setDaemon(true);
            return thread;
          });
  /** Number of the latest page request; older requests are skipped or discarded. */
  private final AtomicInteger pageGeneration = new AtomicInteger();
  /**
   * Number of the page request the pdf-worker is running. The presenter answers on the
   * same thread during that call, so its listener can tell which request it answers.
   */
  private volatile int runningGeneration;
  /** Re-fits the page shortly after the window stops resizing. */
  private final Timer refitTimer = new Timer(REFIT_DELAY_MS, event -> refitIfNeeded());

  private AnnotationSidebarPanel sidebarPanel;
  private DashboardPanel dashboardPanel;
  private AnnotationOverlayPanel annotationOverlay;
  private File lastDirectory;
  private String documentId;
  private String documentTitle;
  private String filePath;
  private int pageCount;
  /** Page on screen. */
  private int currentPage = 1;
  /** Page most recently asked for, which may still be loading. */
  private int requestedPage = 1;
  /** Zoom on screen, in logical pixels per PDF point. */
  private double zoom = 1.0;
  /** Whether the page on screen is fitted to the window width. */
  private boolean fitWidth = true;
  /** Available width the page on screen was fitted to, or -1. */
  private int fittedWidth = -1;
  private boolean annotationsVisible = true;
  private PendingRequest pendingRequest;

  /** Creates a standalone preview window without a backend. */
  public MainFrame() {
    this(null, null, null, null, null, null, null, null);
  }

  /**
   * Creates the window wired to the use cases.
   *
   * @param addAnnotationController annotation controller, or null
   * @param addAnnotationViewModel annotation view model, or null
   * @param importPdfController import controller, or null
   * @param importPdfViewModel import view model, or null
   * @param pageController navigate page controller, or null
   * @param pageViewModel navigate page view model, or null
   * @param textController text selection controller, or null
   * @param textViewModel text selection view model, or null
   */
  public MainFrame(
      final AddAnnotationController addAnnotationController,
      final AddAnnotationViewModel addAnnotationViewModel,
      final ImportPdfController importPdfController,
      final ImportPdfViewModel importPdfViewModel,
      final NavigatePageController pageController,
      final NavigatePageViewModel pageViewModel,
      final SelectTextController textController,
      final SelectTextViewModel textViewModel) {
    this(
        addAnnotationController,
        addAnnotationViewModel,
        importPdfController,
        importPdfViewModel,
        pageController,
        pageViewModel,
        textController,
        textViewModel,
        Collections.emptyList(),
        null,
        null,
        null,
        null);
  }

  /** Creates the wired window and populates the dashboard with saved documents. */
  public MainFrame(
      final AddAnnotationController addAnnotationController,
      final AddAnnotationViewModel addAnnotationViewModel,
      final ImportPdfController importPdfController,
      final ImportPdfViewModel importPdfViewModel,
      final NavigatePageController pageController,
      final NavigatePageViewModel pageViewModel,
      final SelectTextController textController,
      final SelectTextViewModel textViewModel,
      final List<PdfDocument> savedDocuments) {
    this(
        addAnnotationController,
        addAnnotationViewModel,
        importPdfController,
        importPdfViewModel,
        pageController,
        pageViewModel,
        textController,
        textViewModel,
        savedDocuments,
        null,
        null,
        null,
        null);
  }

  /** Creates the wired window with saved annotation loading. */
  public MainFrame(
      final AddAnnotationController addAnnotationController,
      final AddAnnotationViewModel addAnnotationViewModel,
      final ImportPdfController importPdfController,
      final ImportPdfViewModel importPdfViewModel,
      final NavigatePageController pageController,
      final NavigatePageViewModel pageViewModel,
      final SelectTextController textController,
      final SelectTextViewModel textViewModel,
      final List<PdfDocument> savedDocuments,
      final LoadAnnotationsController annotationsController,
      final LoadAnnotationsViewModel annotationsViewModel) {
    this(
        addAnnotationController,
        addAnnotationViewModel,
        importPdfController,
        importPdfViewModel,
        pageController,
        pageViewModel,
        textController,
        textViewModel,
        savedDocuments,
        annotationsController,
        annotationsViewModel,
        null,
        null);
  }

  /** Creates the wired window with annotation deletion and saved documents. */
  public MainFrame(
      final AddAnnotationController addAnnotationController,
      final AddAnnotationViewModel addAnnotationViewModel,
      final ImportPdfController importPdfController,
      final ImportPdfViewModel importPdfViewModel,
      final NavigatePageController pageController,
      final NavigatePageViewModel pageViewModel,
      final SelectTextController textController,
      final SelectTextViewModel textViewModel,
      final DeleteAnnotationController deleteController,
      final DeleteAnnotationViewModel deleteViewModel,
      final List<PdfDocument> savedDocuments) {
    this(
        addAnnotationController,
        addAnnotationViewModel,
        importPdfController,
        importPdfViewModel,
        pageController,
        pageViewModel,
        textController,
        textViewModel,
        savedDocuments,
        null,
        null,
        deleteController,
        deleteViewModel);
  }

  /** Creates the wired window with saved annotation loading and deletion. */
  public MainFrame(
      final AddAnnotationController addAnnotationController,
      final AddAnnotationViewModel addAnnotationViewModel,
      final ImportPdfController importPdfController,
      final ImportPdfViewModel importPdfViewModel,
      final NavigatePageController pageController,
      final NavigatePageViewModel pageViewModel,
      final SelectTextController textController,
      final SelectTextViewModel textViewModel,
      final List<PdfDocument> savedDocuments,
      final LoadAnnotationsController annotationsController,
      final LoadAnnotationsViewModel annotationsViewModel,
      final DeleteAnnotationController deleteController,
      final DeleteAnnotationViewModel deleteViewModel) {
    super(APP_TITLE);
    this.annotationController = addAnnotationController;
    this.deleteAnnotationController = deleteController;
    this.importController = importPdfController;
    this.loadAnnotationsController = annotationsController;
    this.navigateController = pageController;
    this.selectTextController = textController;
    this.savedDocuments = savedDocuments;
    if (addAnnotationViewModel != null) {
      addAnnotationViewModel.addPropertyChangeListener(
          event ->
              onEdt(() -> onAnnotationState((AddAnnotationViewModelState) event.getNewValue())));
    }
    if (deleteViewModel != null) {
      deleteViewModel.addPropertyChangeListener(
          event ->
              onEdt(
                  () ->
                      onDeleteAnnotationState(
                          (DeleteAnnotationViewModelState) event.getNewValue())));
    }
    if (importPdfViewModel != null) {
      importPdfViewModel.addPropertyChangeListener(
          event -> onEdt(() -> onImportState((ImportPdfViewModelState) event.getNewValue())));
    }
    if (annotationsViewModel != null) {
      annotationsViewModel.addPropertyChangeListener(
          event ->
              onEdt(
                  () ->
                      onLoadAnnotationsState(
                          (LoadAnnotationsViewModelState) event.getNewValue())));
    }
    if (pageViewModel != null) {
      pageViewModel.addPropertyChangeListener(
          event -> {
            final int generation = runningGeneration;
            final NavigatePageViewModelState state =
                (NavigatePageViewModelState) event.getNewValue();
            onEdt(() -> onNavigateState(state, generation));
          });
    }
    if (textViewModel != null) {
      textViewModel.addPropertyChangeListener(event -> onEdt(() -> onSelectTextEvent(event)));
    }
    buildUi();
  }

  private void buildUi() {
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setLayout(new BorderLayout());
    add(toolbarPanel, BorderLayout.NORTH);

    dashboardPanel =
        new DashboardPanel(savedDocuments, this::onImportPdf, this::openSelectedDocument);
    cardPanel.add(dashboardPanel, DASHBOARD_CARD);
    cardPanel.add(viewerPanel, VIEWER_CARD);
    add(cardPanel, BorderLayout.CENTER);

    sidebarPanel =
        new AnnotationSidebarPanel(
            this::setStatus, this::requestAnnotation, this::requestDeleteAnnotation);
    sidebarPanel.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
    add(sidebarPanel, BorderLayout.EAST);
    add(statusLabel, BorderLayout.SOUTH);

    annotationOverlay = viewerPanel.getOverlay();
    annotationOverlay.setSelectionGestures(this);
    annotationOverlay.setDeleteAnnotationHandler(this::requestDeleteAnnotation);
    annotationOverlay.setMode(AnnotationOverlayPanel.Mode.SELECT_TEXT);
    toolbarPanel.setSelectTextMode(true);
    viewerPanel.bindTextShortcuts(this::copySelection, this::selectAllText);
    viewerPanel.bindHighlightShortcut(this::highlightSelection);
    refitTimer.setRepeats(false);
    viewerPanel.addViewportResizeListener(refitTimer::restart);

    setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
    setLocationByPlatform(true);
    updatePageControls();
  }

  // ---------------------------------------------------------------- import

  @Override
  public void onImportPdf() {
    if (importController == null) {
      setStatus("PDF import is not wired in this preview.");
      return;
    }
    final JFileChooser chooser = new JFileChooser(lastDirectory);
    chooser.setDialogTitle("Import PDF");
    chooser.setFileFilter(new FileNameExtensionFilter("PDF documents (*.pdf)", "pdf"));
    if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
      return;
    }
    final File file = chooser.getSelectedFile();
    lastDirectory = file.getParentFile();
    setStatus("Opening " + file.getName() + "...");
    final String path = file.getAbsolutePath();
    pdfWorker.execute(() -> importController.importPdf(path));
  }

  private void onImportState(final ImportPdfViewModelState state) {
    setStatus(state.getMessage());
    if (!state.isSuccess()) {
      JOptionPane.showMessageDialog(
          this, state.getMessage(), "Could not import PDF", JOptionPane.ERROR_MESSAGE);
      return;
    }
    documentId = state.getDocumentId();
    documentTitle = state.getTitle();
    filePath = state.getFilePath();
    pageCount = state.getPageCount();
    dashboardPanel.addOrUpdateDocument(
      new PdfDocument(documentId, documentTitle, filePath, pageCount));
    currentPage = 1;
    requestedPage = 1;
    fitWidth = true;
    fittedWidth = -1;
    pendingRequest = null;
    annotationOverlay.clearMarkers();
    annotationOverlay.clearPendingPosition();
    viewerPanel.getTextLayer().clear();
    viewerPanel.getTextLayer().clearHighlights();
    viewerPanel.getTextLayer().setPage(1);
    sidebarPanel.clearSavedEntries();
    setTitle(APP_TITLE + " - " + documentTitle);
    cardLayout.show(cardPanel, VIEWER_CARD);
    viewerPanel.getOverlay().setPage(1);
    updatePageControls();
    loadSavedAnnotations(documentId);
    // Lay out the viewer first so fit-to-width sees its real width.
    SwingUtilities.invokeLater(() -> requestPage(1, ZoomAction.FIT_WIDTH));
  }

  private void loadSavedAnnotations(final String openedDocumentId) {
    if (loadAnnotationsController == null) {
      return;
    }
    pdfWorker.execute(() -> loadAnnotationsController.loadForDocument(openedDocumentId));
  }

  private void onLoadAnnotationsState(final LoadAnnotationsViewModelState state) {
    if (!state.isSuccess()) {
      if (state.getDocumentId() != null && state.getDocumentId().equals(documentId)) {
        setStatus("Could not load saved annotations: " + state.getMessage());
      }
      return;
    }
    if (!state.getDocumentId().equals(documentId)) {
      return;
    }
    for (LoadAnnotationsViewModelState.AnnotationState annotation : state.getAnnotations()) {
      if (annotation.isHighlight()) {
        viewerPanel.getTextLayer().addHighlight(
            annotation.getId(),
            annotation.getPage(),
            annotation.getStartGlyph(),
            annotation.getEndGlyph());
        sidebarPanel.addSavedHighlight(annotation.getId(), annotation.getLatex());
        continue;
      }
      final double x = annotation.getX() == null ? 0.5 : annotation.getX();
      final double y = annotation.getY() == null ? 0.5 : annotation.getY();
      viewerPanel.getOverlay().addMarker(
          new AnnotationOverlayPanel.PlacedAnnotation(
              annotation.getId(), annotation.getPage(), x, y, annotation.getLatex()));
      sidebarPanel.addSavedEntry(annotation.getId(), annotation.getLatex());
    }
  }

  private void openSelectedDocument(final PdfDocument document) {
    if (importController == null) {
      setStatus("PDF import is not wired in this preview.");
      return;
    }
    setStatus("Opening " + document.getTitle() + "...");
    pdfWorker.execute(() -> importController.importPdf(document.getFilePath()));
  }

  // ------------------------------------------------- page display (UC2)

  /** What a page request does to the zoom. */
  private enum ZoomAction { KEEP, IN, OUT, FIT_WIDTH }

  /**
   * Asks the navigate page use case for a page on the pdf-worker thread. Requests that
   * are superseded before they start are skipped.
   */
  private void requestPage(final int page, final ZoomAction action) {
    if (filePath == null || navigateController == null) {
      return;
    }
    requestedPage = page;
    final int generation = pageGeneration.incrementAndGet();
    final NavigatePageControllerRequest request =
        new NavigatePageControllerRequest(
            filePath,
            pageCount,
            page,
            zoom,
            fitWidth,
            viewerPanel.getAvailablePageWidth(),
            deviceScale());
    pdfWorker.execute(
        () -> {
          if (generation != pageGeneration.get()) {
            return; // The user has already moved on.
          }
          runningGeneration = generation;
          switch (action) {
            case IN:
              navigateController.zoomIn(request);
              break;
            case OUT:
              navigateController.zoomOut(request);
              break;
            case FIT_WIDTH:
              navigateController.fitToWidth(request);
              break;
            default:
              navigateController.showPage(request);
              break;
          }
        });
  }

  private void onNavigateState(final NavigatePageViewModelState state, final int generation) {
    if (generation != pageGeneration.get()) {
      return; // Answer to a request that has since been replaced.
    }
    setStatus(state.getMessage());
    if (!state.isSuccess()) {
      requestedPage = currentPage;
      updatePageControls();
      return;
    }
    if (!state.getFilePath().equals(filePath)) {
      return;
    }
    final boolean pageChanged =
        state.getPage() != currentPage || !viewerPanel.getTextLayer().isLoaded();
    currentPage = state.getPage();
    requestedPage = currentPage;
    zoom = state.getZoom();
    fitWidth = state.isFitWidth();
    fittedWidth = state.getFittedWidth();
    viewerPanel.showPage(
        state.getPixels(),
        state.getImageWidth(),
        state.getImageHeight(),
        state.getDisplayWidth(),
        state.getDisplayHeight());
    updatePageControls();
    if (pageChanged) {
      final AnnotationOverlayPanel overlay = viewerPanel.getOverlay();
      overlay.setPage(currentPage);
      annotationOverlay.clearPendingPosition();
      viewerPanel.getTextLayer().clear();
      viewerPanel.getTextLayer().setPage(currentPage);
      viewerPanel.scrollToTop();
      loadTextLayer();
    }
  }

  /** Loads the selectable text of the page on screen. Positions are page fractions, so
   * the same text layer stays valid at every zoom. */
  private void loadTextLayer() {
    if (selectTextController == null) {
      return;
    }
    final String path = filePath;
    final int page = currentPage;
    pdfWorker.execute(() -> selectTextController.loadTextLayer(path, page));
  }

  /** Screen pixels per logical pixel, for example 1.5 at 150% Windows display scaling. */
  private double deviceScale() {
    final GraphicsConfiguration configuration = getGraphicsConfiguration();
    if (configuration == null) {
      return 1.0;
    }
    return Math.max(1.0, configuration.getDefaultTransform().getScaleX());
  }

  private void refitIfNeeded() {
    if (fitWidth && filePath != null
        && Math.abs(viewerPanel.getAvailablePageWidth() - fittedWidth) > REFIT_THRESHOLD) {
      requestPage(requestedPage, ZoomAction.KEEP);
    }
  }

  @Override
  public void onPreviousPage() {
    if (filePath != null && requestedPage > 1) {
      requestPage(Math.min(requestedPage, pageCount) - 1, ZoomAction.KEEP);
    }
  }

  @Override
  public void onNextPage() {
    if (filePath != null && requestedPage < pageCount) {
      requestPage(requestedPage + 1, ZoomAction.KEEP);
    }
  }

  @Override
  public void onGoToPage(final int page) {
    if (filePath == null) {
      updatePageControls();
      return;
    }
    requestPage(page, ZoomAction.KEEP);
  }

  @Override
  public void onZoomIn() {
    requestPage(requestedPage, ZoomAction.IN);
  }

  @Override
  public void onZoomOut() {
    requestPage(requestedPage, ZoomAction.OUT);
  }

  @Override
  public void onFitWidth() {
    requestPage(requestedPage, ZoomAction.FIT_WIDTH);
  }

  private void updatePageControls() {
    toolbarPanel.setPageIndicator(filePath == null ? 0 : currentPage, pageCount);
  }

  // -------------------------------------------------------- text selection

  @Override
  public void onSelectTextMode() {
    viewerPanel.getOverlay().setMode(AnnotationOverlayPanel.Mode.SELECT_TEXT);
    setStatus("Select text: drag across text, then press Ctrl+C to copy or Ctrl+Shift+H to"
        + " highlight (again to remove), or right-click.");
  }

  @Override
  public void onPlaceNoteMode() {
    viewerPanel.getOverlay().setMode(AnnotationOverlayPanel.Mode.PLACE_NOTE);
    viewerPanel.getTextLayer().clearSelection();
    setStatus("Place note: click where the note goes, then type it in the sidebar."
        + " Right-click the note or press Ctrl+M to insert math.");
  }

  @Override
  public void selectionStarted(final double x, final double y) {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    if (!layer.isLoaded()) {
      setStatus(filePath == null ? "Import a PDF first." : "The page text is still loading.");
      return;
    }
    if (!layer.hasText()) {
      setStatus("This page has no selectable text. It may be a scanned image.");
      return;
    }
    layer.beginSelection(x, y);
  }

  @Override
  public void selectionDragged(final double x, final double y) {
    viewerPanel.getTextLayer().extendSelection(x, y);
  }

  @Override
  public void selectionFinished() {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    if (layer.hasSelection()) {
      setStatus(layer.selectedBoxCount() + " characters selected. Press Ctrl+C to copy"
          + " or Ctrl+Shift+H to highlight.");
    } else {
      layer.clearSelection();
    }
  }

  @Override
  public void contextMenuRequested(final MouseEvent event) {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    final JPopupMenu menu = new JPopupMenu();
    final JMenuItem copy = new JMenuItem("Copy");
    copy.setEnabled(layer.hasSelection());
    copy.addActionListener(action -> copySelection());
    final JMenuItem highlight = new JMenuItem("Highlight");
    highlight.setAccelerator(ViewerPanel.highlightShortcut());
    highlight.setToolTipText("Highlight the selection; on highlighted text, remove the highlight");
    highlight.setEnabled(
        layer.hasSelection() && documentId != null && highlightTextController != null);
    highlight.addActionListener(action -> highlightSelection());
    final JMenuItem selectAll = new JMenuItem("Select all on this page");
    selectAll.setEnabled(layer.hasText());
    selectAll.addActionListener(action -> selectAllText());
    final double noteX = annotationOverlay.fractionX(event);
    final double noteY = annotationOverlay.fractionY(event);
    final JMenuItem addNote = new JMenuItem("Add note here");
    addNote.setEnabled(documentId != null);
    addNote.addActionListener(action -> startNoteAt(noteX, noteY));
    menu.add(addNote);
    menu.addSeparator();
    menu.add(copy);
    menu.add(highlight);
    menu.add(selectAll);
    menu.show(event.getComponent(), event.getX(), event.getY());
  }

  /** Marks where the next note goes and moves the caret to the note editor. */
  private void startNoteAt(final double x, final double y) {
    annotationOverlay.setPendingPosition(x, y);
    sidebarPanel.focusEditor();
    setStatus("Type the note in the sidebar, then click Add annotation."
        + " Right-click the note or press Ctrl+M to insert math.");
  }

  private void selectAllText() {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    if (!layer.hasText()) {
      return;
    }
    if (viewerPanel.getOverlay().getMode() != AnnotationOverlayPanel.Mode.SELECT_TEXT) {
      toolbarPanel.setSelectTextMode(true);
      onSelectTextMode();
    }
    layer.selectAll();
    setStatus("Selected all text on page " + currentPage + ". Press Ctrl+C to copy.");
  }

  private void copySelection() {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    if (selectTextController == null || filePath == null) {
      return;
    }
    if (!layer.hasSelection()) {
      setStatus("Nothing selected. Use Select text and drag across some text.");
      return;
    }
    final String path = filePath;
    final int page = currentPage;
    final int anchor = layer.getAnchorIndex();
    final int focus = layer.getFocusIndex();
    pdfWorker.execute(() -> selectTextController.copySelection(path, page, anchor, focus));
  }

  private void onSelectTextEvent(final PropertyChangeEvent event) {
    switch (event.getPropertyName()) {
      case SelectTextViewModel.TEXT_LAYER_PROPERTY: {
        final TextLayerViewModelState state = (TextLayerViewModelState) event.getNewValue();
        if (state.getFilePath().equals(filePath) && state.getPage() == currentPage) {
          viewerPanel.getTextLayer().setBoxes(state.getBoxes());
        }
        break;
      }
      case SelectTextViewModel.COPIED_TEXT_PROPERTY: {
        final String text = (String) event.getNewValue();
        try {
          Toolkit.getDefaultToolkit()
              .getSystemClipboard()
              .setContents(new StringSelection(text), null);
          setStatus("Copied " + text.length() + " characters.");
        } catch (IllegalStateException exception) {
          setStatus("The clipboard is busy; try copying again.");
        }
        break;
      }
      case SelectTextViewModel.ERROR_PROPERTY:
        setStatus((String) event.getNewValue());
        break;
      default:
        break;
    }
  }

  // ------------------------------------------------------------ highlights

  /**
   * Wires text highlighting. Called by the composition root so the existing
   * constructors remain unchanged.
   *
   * @param controller the highlight controller
   * @param viewModel the highlight view model
   */
  public void configureHighlighting(
      final HighlightTextController controller, final HighlightTextViewModel viewModel) {
    this.highlightTextController = controller;
    viewModel.addPropertyChangeListener(
        event -> onEdt(() -> onHighlightState((HighlightTextViewModelState) event.getNewValue())));
  }

  private void highlightSelection() {
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    if (highlightTextController == null) {
      setStatus("Highlighting is not wired in this preview.");
      return;
    }
    if (documentId == null) {
      setStatus("Import a PDF before highlighting.");
      return;
    }
    if (!layer.hasSelection()) {
      setStatus("Nothing selected. Use Select text and drag across some text.");
      return;
    }
    final String document = documentId;
    final String path = filePath;
    final int page = currentPage;
    final int anchor = layer.getAnchorIndex();
    final int focus = layer.getFocusIndex();
    pdfWorker.execute(
        () -> highlightTextController.highlight(document, path, page, anchor, focus));
  }

  private void onHighlightState(final HighlightTextViewModelState state) {
    setStatus(state.getMessage());
    if (!state.isSuccess()) {
      return;
    }
    final TextSelectionLayer layer = viewerPanel.getTextLayer();
    layer.clearSelection();
    for (String removedId : state.getRemovedAnnotationIds()) {
      layer.removeHighlight(removedId);
      sidebarPanel.removeSavedEntry(removedId);
    }
    if (state.getAnnotationId() != null) {
      layer.addHighlight(
          state.getAnnotationId(), state.getPage(), state.getStartIndex(), state.getEndIndex());
      sidebarPanel.addSavedHighlight(state.getAnnotationId(), state.getText());
    }
  }

  // ----------------------------------------------------------- annotations

  private void requestAnnotation(final String content) {
    if (annotationController == null) {
      setStatus("Annotation backend is not wired in this preview.");
      return;
    }
    if (documentId == null) {
      setStatus("Import a PDF before adding notes.");
      return;
    }
    final AnnotationOverlayPanel overlay = viewerPanel.getOverlay();
    if (!overlay.hasPendingPosition()) {
      setStatus("Right-click the page and choose \"Add note here\", or use Place note"
          + " and click where the note goes.");
      return;
    }
    final Double x = overlay.getPendingX();
    final Double y = overlay.getPendingY();
    pendingRequest = new PendingRequest(currentPage, x, y, content);
    final AddAnnotationControllerPosition position =
        new AddAnnotationControllerPosition(x, y, null, null);
    annotationController.addAnnotation(
        documentId, currentPage, position, content, MANUAL_KIND, null);
  }

  private void onAnnotationState(final AddAnnotationViewModelState state) {
    setStatus(state.getMessage());
    if (state.isSuccess() && pendingRequest != null) {
      annotationOverlay.addMarker(
          new AnnotationOverlayPanel.PlacedAnnotation(
              state.getAnnotationId(),
              pendingRequest.page,
              pendingRequest.pageX,
              pendingRequest.pageY,
              pendingRequest.content));
      sidebarPanel.addSavedEntry(state.getAnnotationId(), pendingRequest.content);
      sidebarPanel.clearEditor();
      annotationOverlay.clearPendingPosition();
      pendingRequest = null;
    }
  }

  private void requestDeleteAnnotation(final String annotationId) {
    if (deleteAnnotationController == null) {
      setStatus("Annotation backend is not wired in this preview.");
      return;
    }
    setStatus("Deleting annotation...");
    pdfWorker.execute(() -> deleteAnnotationController.deleteAnnotation(annotationId));
  }

  private void onDeleteAnnotationState(final DeleteAnnotationViewModelState state) {
    setStatus(state.getMessage());
    if (state.isSuccess() && state.getDeletedAnnotationId() != null) {
      annotationOverlay.removeMarker(state.getDeletedAnnotationId());
      viewerPanel.getTextLayer().removeHighlight(state.getDeletedAnnotationId());
      sidebarPanel.removeSavedEntry(state.getDeletedAnnotationId());
    }
  }

  @Override
  public void onToggleAnnotations() {
    annotationsVisible = !annotationsVisible;
    viewerPanel.getOverlay().setAnnotationsVisible(annotationsVisible);
    setStatus(annotationsVisible ? "Annotations shown" : "Annotations hidden");
  }

  // ----------------------------------------------------------------- other

  @Override
  public void onSave() {
    if (documentId == null) {
      setStatus("No document open yet — import a PDF to start taking notes.");
    } else {
      setStatus("All changes are saved automatically to the local database"
          + " as you add or delete notes.");
    }
  }

  @Override
  public void onShowDashboard() {
    dashboardPanel.clearSelection();
    cardLayout.show(cardPanel, DASHBOARD_CARD);
    setStatus("Saved-documents dashboard");
  }

  // ------------------------------------------------------------- explanation

  /**
   * Wires the LLM explanation feature. Called by the composition root so the existing
   * constructors remain unchanged.
   *
   * @param controller the explanation controller
   * @param viewModel the explanation view model
   * @param availableProviders the strategies that are configured (for the selector)
   */
  public void configureExplanation(
      final ExplainNoteController controller,
      final ExplainNoteViewModel viewModel,
      final Collection<ExplanationProvider> availableProviders) {
    this.explainNoteController = controller;
    sidebarPanel.configureExplanation(
        this::requestExplanation,
        this::onProviderChanged,
        availableProviders,
        ExplanationProvider.OFFLINE);
    viewModel.addPropertyChangeListener(event -> onEdt(() -> onExplanationEvent(event)));
  }

  private void onProviderChanged(final ExplanationProvider provider) {
    if (explainNoteController != null) {
      explainNoteController.setProvider(provider);
      setStatus("Explanation provider: " + provider.getLabel());
    }
  }

  private void requestExplanation(final String noteText) {
    if (explainNoteController == null) {
      setStatus("Explanation is not wired in this preview.");
      return;
    }
    sidebarPanel.showExplainTab();
    setStatus("Asking for an explanation...");
    final String path = filePath;
    final int page = currentPage;
    pdfWorker.execute(() -> explainNoteController.explain(noteText, path, page));
  }

  private void onExplanationEvent(final PropertyChangeEvent event) {
    switch (event.getPropertyName()) {
      case ExplainNoteViewModel.RESULT_PROPERTY: {
        final ExplainNoteViewModelState state =
            (ExplainNoteViewModelState) event.getNewValue();
        sidebarPanel.setExplanationResult(state.getExplanation());
        setStatus("Explanation from " + state.getProvider().getLabel());
        break;
      }
      case ExplainNoteViewModel.ERROR_PROPERTY:
        setStatus((String) event.getNewValue());
        break;
      default:
        break;
    }
  }

  private void setStatus(final String message) {
    statusLabel.setText(message);
  }

  private static void onEdt(final Runnable action) {
    if (SwingUtilities.isEventDispatchThread()) {
      action.run();
    } else {
      SwingUtilities.invokeLater(action);
    }
  }
}
