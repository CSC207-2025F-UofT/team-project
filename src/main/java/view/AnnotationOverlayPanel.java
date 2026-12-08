package view;

import interface_adapter.add_annotation.NoteDisplayFormatter;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;

/**
 * Transparent overlay layered above the PDF page. It is sized exactly to the rendered
 * page, so every position it reports is a fraction (0 to 1) of the page, independent
 * of zoom and window size. It draws the annotation markers placed on the current page.
 *
 * <p>The overlay receives all mouse input over the page and interprets it according
 * to its {@link Mode}: in {@link Mode#PLACE_NOTE} a click chooses where the next note
 * goes; in {@link Mode#SELECT_TEXT} drags are forwarded to a {@link SelectionGestures}
 * listener.
 */
public final class AnnotationOverlayPanel extends JPanel {
  private static final long serialVersionUID = 1L;
  /** Widest a note on the page may be before its text wraps, in pixels. */
  private static final int MARKER_WRAP_WIDTH = 220;
  /** Padding inside a note on the page, in pixels. */
  private static final int MARKER_PADDING = 3;
  /** Background of a note on the page. */
  private static final Color MARKER_BACKGROUND = new Color(255, 244, 180);
  /** Diameter of the pending-position dot in pixels. */
  private static final int PENDING_DOT = 8;

  /** A placed annotation marker stored in normalized page coordinates. */
  public static final class PlacedAnnotation {
    /** Persisted annotation identifier. */
    private final String id;
    /** One-based page the annotation belongs to. */
    private final int page;
    /** Normalized horizontal position in the range [0, 1]. */
    private final double pageX;
    /** Normalized vertical position in the range [0, 1]. */
    private final double pageY;
    /** Note content as entered by the user, with any math between LaTeX delimiters. */
    private final String content;

    /**
     * Creates a placed annotation.
     *
     * @param annotationId persisted annotation identifier
     * @param pageNumber one-based page
     * @param normalizedX normalized x coordinate
     * @param normalizedY normalized y coordinate
     * @param text note content, with any math between LaTeX delimiters
     */
    public PlacedAnnotation(
        final String annotationId,
        final int pageNumber,
        final double normalizedX,
        final double normalizedY,
        final String text) {
      this.id = annotationId;
      this.page = pageNumber;
      this.pageX = normalizedX;
      this.pageY = normalizedY;
      this.content = text;
    }

    /** Returns the persisted annotation identifier. */
    public String getId() {
      return id;
    }

    /** Returns the one-based page. */
    public int getPage() {
      return page;
    }

    /** Returns the normalized x coordinate. */
    public double getX() {
      return pageX;
    }

    /** Returns the normalized y coordinate. */
    public double getY() {
      return pageY;
    }

    /** Returns the annotation content. */
    public String getContent() {
      return content;
    }
  }

  /** What a mouse gesture on the page does. */
  public enum Mode {
    /** Dragging selects text. */
    SELECT_TEXT,
    /** Clicking chooses where the next note goes. */
    PLACE_NOTE
  }

  /** Receives text-selection gestures in page fractions. */
  public interface SelectionGestures {
    /**
     * The user pressed the primary button on the page.
     *
     * @param x horizontal page fraction
     * @param y vertical page fraction
     */
    void selectionStarted(double x, double y);

    /**
     * The user dragged with the primary button held.
     *
     * @param x horizontal page fraction
     * @param y vertical page fraction
     */
    void selectionDragged(double x, double y);

    /** The user released the primary button. */
    void selectionFinished();

    /**
     * The user asked for the context menu.
     *
     * @param event the triggering mouse event, in overlay coordinates
     */
    void contextMenuRequested(MouseEvent event);
  }

  /** Markers keyed by one-based page number. */
  private final Map<Integer, List<PlacedAnnotation>> annotationsByPage = new HashMap<>();
  /** Pending normalized x coordinate, or null when the user has not clicked. */
  private Double pendingX;
  /** Pending normalized y coordinate, or null when the user has not clicked. */
  private Double pendingY;
  /** Page currently displayed in the viewer. */
  private int currentPage = 1;
  /** Whether saved annotation markers are visible. */
  private boolean annotationsVisible = true;
  /** What mouse gestures currently do. */
  private Mode mode = Mode.PLACE_NOTE;
  /** Listener for selection gestures, or null. */
  private transient SelectionGestures selectionGestures;
  /** Callback for deleting a persisted annotation. */
  private transient Consumer<String> deleteAnnotationHandler;
  /** Whether a selection drag is in progress. */
  private boolean selecting;

  /** Creates the overlay and wires mouse and resize handling. */
  public AnnotationOverlayPanel() {
    setOpaque(false);
    setLayout(null);
    setFocusable(true);
    setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    final MouseAdapter mouse =
        new MouseAdapter() {
          @Override
          public void mousePressed(final MouseEvent event) {
            requestFocusInWindow();
            if (maybeShowContextMenu(event) || !SwingUtilities.isLeftMouseButton(event)) {
              return;
            }
            if (mode == Mode.SELECT_TEXT && selectionGestures != null && hasSize()) {
              selecting = true;
              selectionGestures.selectionStarted(fractionX(event), fractionY(event));
            }
          }

          @Override
          public void mouseDragged(final MouseEvent event) {
            if (selecting) {
              selectionGestures.selectionDragged(fractionX(event), fractionY(event));
            }
          }

          @Override
          public void mouseReleased(final MouseEvent event) {
            if (selecting && SwingUtilities.isLeftMouseButton(event)) {
              selecting = false;
              selectionGestures.selectionFinished();
            }
            maybeShowContextMenu(event);
          }

          @Override
          public void mouseClicked(final MouseEvent event) {
            if (mode != Mode.PLACE_NOTE || !hasSize()
                || !SwingUtilities.isLeftMouseButton(event)) {
              return;
            }
            pendingX = fractionX(event);
            pendingY = fractionY(event);
            repaint();
          }
        };
    addMouseListener(mouse);
    addMouseMotionListener(mouse);
    addComponentListener(
        new ComponentAdapter() {
          @Override
          public void componentResized(final ComponentEvent event) {
            relayoutMarkers();
          }
        });
  }

  /**
   * Sets what mouse gestures do, and the matching cursor.
   *
   * @param newMode the new mode
   */
  public void setMode(final Mode newMode) {
    this.mode = newMode;
    selecting = false;
    if (newMode == Mode.SELECT_TEXT) {
      setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
      clearPendingPosition();
    } else {
      setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    }
  }

  /** Returns what mouse gestures currently do. */
  public Mode getMode() {
    return mode;
  }

  /**
   * Sets the listener for text-selection gestures.
   *
   * @param listener the listener, or null
   */
  public void setSelectionGestures(final SelectionGestures listener) {
    this.selectionGestures = listener;
  }

  /** Sets the callback invoked by a marker's delete menu. */
  public void setDeleteAnnotationHandler(final Consumer<String> handler) {
    this.deleteAnnotationHandler = handler;
  }

  /** Removes every marker, for example when another document is opened. */
  public void clearMarkers() {
    annotationsByPage.clear();
    relayoutMarkers();
  }

  /**
   * Sets the current page and shows only that page's markers.
   *
   * @param page the one-based page to display
   */
  public void setPage(final int page) {
    if (page < 1) {
      throw new IllegalArgumentException("page must be positive");
    }
    this.currentPage = page;
    relayoutMarkers();
  }

  /**
   * Adds a saved annotation marker and shows it on its page.
   *
   * @param annotation the marker to add
   */
  public void addMarker(final PlacedAnnotation annotation) {
    annotationsByPage.computeIfAbsent(annotation.getPage(), key -> new java.util.ArrayList<>())
        .add(annotation);
    relayoutMarkers();
  }

  /** Removes a marker by annotation ID from every page. */
  public void removeMarker(final String annotationId) {
    for (List<PlacedAnnotation> pageAnnotations : annotationsByPage.values()) {
      pageAnnotations.removeIf(annotation -> annotation.getId().equals(annotationId));
    }
    relayoutMarkers();
  }

  /**
   * Toggles whether saved annotation markers are drawn.
   *
   * @param visible true to show markers, false to hide them
   */
  public void setAnnotationsVisible(final boolean visible) {
    this.annotationsVisible = visible;
    relayoutMarkers();
  }

  /** Returns the pending normalized x coordinate, or null if no position was chosen. */
  public Double getPendingX() {
    return pendingX;
  }

  /** Returns the pending normalized y coordinate, or null if no position was chosen. */
  public Double getPendingY() {
    return pendingY;
  }

  /** Returns whether a pending click position exists. */
  public boolean hasPendingPosition() {
    return pendingX != null && pendingY != null;
  }

  /**
   * Chooses where the next note goes, as if the user had clicked there in place-note mode.
   *
   * @param x horizontal page fraction
   * @param y vertical page fraction
   */
  public void setPendingPosition(final double x, final double y) {
    pendingX = clamp01(x);
    pendingY = clamp01(y);
    repaint();
  }

  /**
   * Converts a mouse event on this overlay into a horizontal page fraction.
   *
   * @param event a mouse event in overlay coordinates
   * @return the horizontal page fraction, from 0 to 1
   */
  public double fractionX(final MouseEvent event) {
    return clamp01(event.getX() / (double) Math.max(1, getWidth()));
  }

  /**
   * Converts a mouse event on this overlay into a vertical page fraction.
   *
   * @param event a mouse event in overlay coordinates
   * @return the vertical page fraction, from 0 to 1
   */
  public double fractionY(final MouseEvent event) {
    return clamp01(event.getY() / (double) Math.max(1, getHeight()));
  }

  /** Clears the pending click position. */
  public void clearPendingPosition() {
    pendingX = null;
    pendingY = null;
    repaint();
  }

  @Override
  protected void paintComponent(final Graphics graphics) {
    super.paintComponent(graphics);
    if (pendingX != null && pendingY != null) {
      final int pixelX = (int) Math.round(pendingX * getWidth());
      final int pixelY = (int) Math.round(pendingY * getHeight());
      graphics.setColor(Color.RED);
      graphics.fillOval(
          pixelX - PENDING_DOT / 2, pixelY - PENDING_DOT / 2, PENDING_DOT, PENDING_DOT);
    }
  }

  private void relayoutMarkers() {
    removeAll();
    if (annotationsVisible) {
      final List<PlacedAnnotation> pageAnnotations =
          annotationsByPage.getOrDefault(currentPage, List.of());
      for (PlacedAnnotation annotation : pageAnnotations) {
        add(buildMarker(annotation));
      }
    }
    revalidate();
    repaint();
  }

  private NoteView buildMarker(final PlacedAnnotation annotation) {
    final NoteView marker = new NoteView();
    marker.setOpaque(true);
    marker.setBackground(MARKER_BACKGROUND);
    marker.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.ORANGE),
        BorderFactory.createEmptyBorder(
            MARKER_PADDING, MARKER_PADDING, MARKER_PADDING, MARKER_PADDING)));
    marker.setWrapWidth(MARKER_WRAP_WIDTH);
    marker.setNote(NoteDisplayFormatter.format(annotation.getContent()));
    if (marker.getLatexProblem() == null) {
      marker.setToolTipText("Right-click to delete this annotation");
    } else {
      marker.setToolTipText(
          "LaTeX error: " + marker.getLatexProblem() + ". Right-click to delete this annotation");
    }
    marker.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mousePressed(final MouseEvent event) {
            showDeleteMenu(event);
          }

          @Override
          public void mouseReleased(final MouseEvent event) {
            showDeleteMenu(event);
          }

          private void showDeleteMenu(final MouseEvent event) {
            if (!event.isPopupTrigger() || deleteAnnotationHandler == null) {
              return;
            }
            final JPopupMenu menu = new JPopupMenu();
            final JMenuItem delete = new JMenuItem("Delete annotation");
            delete.addActionListener(action -> deleteAnnotationHandler.accept(annotation.getId()));
            menu.add(delete);
            menu.show(marker, event.getX(), event.getY());
          }
        });
    final int pointX = (int) Math.round(annotation.getX() * getWidth());
    final int pointY = (int) Math.round(annotation.getY() * getHeight());
    final Dimension size = marker.getPreferredSize();
    final int boundedX = Math.min(pointX, Math.max(0, getWidth() - size.width));
    final int boundedY = Math.min(pointY, Math.max(0, getHeight() - size.height));
    marker.setBounds(boundedX, boundedY, size.width, size.height);
    return marker;
  }

  private boolean maybeShowContextMenu(final MouseEvent event) {
    if (!event.isPopupTrigger() || selectionGestures == null) {
      return false;
    }
    selectionGestures.contextMenuRequested(event);
    return true;
  }

  private boolean hasSize() {
    return getWidth() > 0 && getHeight() > 0;
  }

  private static double clamp01(final double value) {
    if (value < 0.0) {
      return 0.0;
    }
    if (value > 1.0) {
      return 1.0;
    }
    return value;
  }
}
