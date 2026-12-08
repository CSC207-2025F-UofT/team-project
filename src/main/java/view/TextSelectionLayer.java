package view;

import interface_adapter.select_text.TextLayerViewModelState.TextBox;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.JComponent;

/**
 * Transparent layer between the page image and the annotation overlay that remembers
 * where the page's characters are and paints the current text selection.
 *
 * <p>A selection is a range of glyph indexes in reading order, the way PDF viewers
 * select text. A rectangle would cut across the columns of a two-column paper. This
 * layer has no mouse listeners; the overlay above it forwards drag gestures to it.
 *
 * <p>The layer also paints saved highlights, which are glyph ranges too. They are kept
 * for every page and drawn under the selection when their page is shown.
 */
public final class TextSelectionLayer extends JComponent {
  private static final long serialVersionUID = 1L;
  /** Selection highlight colour. */
  private static final Color HIGHLIGHT = new Color(51, 133, 255, 80);
  /** Colour of saved highlights. */
  private static final Color SAVED_HIGHLIGHT = new Color(255, 214, 0, 110);
  /** Vertical distance counts this many times more than horizontal when hit-testing. */
  private static final double VERTICAL_WEIGHT = 4.0;
  /** Boxes start a new highlight run when their tops differ by more than this share of height. */
  private static final double NEW_LINE_SHIFT = 0.6;

  /** Glyph boxes of the page in reading order, or null if not loaded yet. */
  private transient List<TextBox> boxes;
  /** Index where the selection started, or -1. */
  private int anchorIndex = -1;
  /** Index where the selection currently ends, or -1. */
  private int focusIndex = -1;
  /** Whether the pointer moved since the selection started; a plain click selects nothing. */
  private boolean dragged;
  /** One-based page whose highlights are painted. */
  private int currentPage = 1;
  /** Saved highlights keyed by one-based page. */
  private final transient Map<Integer, List<SavedHighlight>> highlightsByPage =
      new HashMap<>();

  /** A saved highlight: its persisted ID and the glyphs it covers. */
  private static final class SavedHighlight {
    /** Persisted annotation identifier. */
    private final String id;
    /** Index of the first highlighted glyph. */
    private final int start;
    /** Index of the last highlighted glyph. */
    private final int end;

    SavedHighlight(final String annotationId, final int startIndex, final int endIndex) {
      this.id = annotationId;
      this.start = startIndex;
      this.end = endIndex;
    }
  }

  /** Creates an empty layer. */
  public TextSelectionLayer() {
    setOpaque(false);
  }

  /**
   * Replaces the page's glyph boxes and clears the selection.
   *
   * @param pageBoxes glyph boxes in reading order
   */
  public void setBoxes(final List<TextBox> pageBoxes) {
    this.boxes = pageBoxes;
    clearSelection();
  }

  /** Forgets the page's text, for example while another page loads. */
  public void clear() {
    this.boxes = null;
    clearSelection();
  }

  /**
   * Sets which page's saved highlights are painted.
   *
   * @param page the one-based page on screen
   */
  public void setPage(final int page) {
    this.currentPage = page;
    repaint();
  }

  /**
   * Adds a saved highlight. It is painted whenever its page is shown.
   *
   * @param annotationId persisted annotation identifier
   * @param page one-based page of the highlight
   * @param startIndex index of the first highlighted glyph
   * @param endIndex index of the last highlighted glyph
   */
  public void addHighlight(
      final String annotationId, final int page, final int startIndex, final int endIndex) {
    highlightsByPage.computeIfAbsent(page, key -> new ArrayList<>())
        .add(new SavedHighlight(annotationId, startIndex, endIndex));
    repaint();
  }

  /**
   * Removes a saved highlight from every page.
   *
   * @param annotationId persisted annotation identifier
   * @return whether a highlight with that identifier was shown
   */
  public boolean removeHighlight(final String annotationId) {
    boolean removed = false;
    for (List<SavedHighlight> pageHighlights : highlightsByPage.values()) {
      removed |= pageHighlights.removeIf(highlight -> highlight.id.equals(annotationId));
    }
    repaint();
    return removed;
  }

  /** Removes every saved highlight, for example when another document is opened. */
  public void clearHighlights() {
    highlightsByPage.clear();
    repaint();
  }

  /** Returns how many saved highlights belong to a page. */
  public int highlightCount(final int page) {
    return highlightsByPage.getOrDefault(page, List.of()).size();
  }

  /** Returns whether the page's text has been loaded. */
  public boolean isLoaded() {
    return boxes != null;
  }

  /** Returns whether the page has any selectable text. */
  public boolean hasText() {
    if (boxes == null) {
      return false;
    }
    for (TextBox box : boxes) {
      if (box.isSelectable()) {
        return true;
      }
    }
    return false;
  }

  /**
   * Starts a selection at the glyph nearest a point.
   *
   * @param x horizontal page fraction
   * @param y vertical page fraction
   */
  public void beginSelection(final double x, final double y) {
    anchorIndex = nearestGlyph(x, y);
    focusIndex = anchorIndex;
    dragged = false;
    repaint();
  }

  /**
   * Extends the selection to the glyph nearest a point.
   *
   * @param x horizontal page fraction
   * @param y vertical page fraction
   */
  public void extendSelection(final double x, final double y) {
    if (anchorIndex < 0) {
      return;
    }
    focusIndex = nearestGlyph(x, y);
    dragged = true;
    repaint();
  }

  /** Selects all text on the page. */
  public void selectAll() {
    if (!hasText()) {
      return;
    }
    anchorIndex = 0;
    focusIndex = boxes.size() - 1;
    dragged = true;
    repaint();
  }

  /** Clears the selection. */
  public void clearSelection() {
    anchorIndex = -1;
    focusIndex = -1;
    dragged = false;
    repaint();
  }

  /** Returns whether some text is selected. */
  public boolean hasSelection() {
    return dragged && anchorIndex >= 0 && focusIndex >= 0;
  }

  /** Returns the index where the selection started. */
  public int getAnchorIndex() {
    return anchorIndex;
  }

  /** Returns the index where the selection ends. */
  public int getFocusIndex() {
    return focusIndex;
  }

  /** Returns how many characters, including spaces, are highlighted. */
  public int selectedBoxCount() {
    if (!hasSelection()) {
      return 0;
    }
    int count = 0;
    for (int i = Math.min(anchorIndex, focusIndex); i <= Math.max(anchorIndex, focusIndex); i++) {
      if (boxes.get(i).isSelectable()) {
        count++;
      }
    }
    return count;
  }

  /** Finds the selectable glyph closest to a point, or -1 if there is none. */
  private int nearestGlyph(final double x, final double y) {
    if (boxes == null) {
      return -1;
    }
    final double pointX = x * getWidth();
    final double pointY = y * getHeight();
    int best = -1;
    double bestScore = Double.POSITIVE_INFINITY;
    for (int i = 0; i < boxes.size(); i++) {
      final TextBox box = boxes.get(i);
      if (!box.isSelectable()) {
        continue;
      }
      final double left = box.getX() * getWidth();
      final double right = left + box.getWidth() * getWidth();
      final double top = box.getY() * getHeight();
      final double bottom = top + box.getHeight() * getHeight();
      final double dx = Math.max(0, Math.max(left - pointX, pointX - right));
      final double dy = Math.max(0, Math.max(top - pointY, pointY - bottom));
      final double score = dx + VERTICAL_WEIGHT * dy;
      if (score < bestScore) {
        bestScore = score;
        best = i;
      }
    }
    return best;
  }

  @Override
  protected void paintComponent(final Graphics graphics) {
    if (boxes == null) {
      return;
    }
    final Graphics2D g2 = (Graphics2D) graphics.create();
    try {
      g2.setColor(SAVED_HIGHLIGHT);
      for (SavedHighlight highlight : highlightsByPage.getOrDefault(currentPage, List.of())) {
        paintRange(g2, highlight.start, highlight.end);
      }
      if (hasSelection()) {
        g2.setColor(HIGHLIGHT);
        paintRange(
            g2, Math.min(anchorIndex, focusIndex), Math.max(anchorIndex, focusIndex));
      }
    } finally {
      g2.dispose();
    }
  }

  /**
   * Fills the selectable glyphs between two indexes, inclusive, one run per line. Indexes
   * outside the page's glyphs are ignored, so a highlight saved against a PDF that has
   * since changed cannot break painting.
   */
  private void paintRange(final Graphics2D g2, final int first, final int last) {
    final int from = Math.max(0, first);
    final int to = Math.min(boxes.size() - 1, last);
    Rectangle2D run = null;
    for (int i = from; i <= to; i++) {
      final TextBox box = boxes.get(i);
      if (box.isLineBreak()) {
        fill(g2, run);
        run = null;
        continue;
      }
      if (!box.isSelectable()) {
        continue;
      }
      final Rectangle2D rect =
          new Rectangle2D.Double(
              box.getX() * getWidth(),
              box.getY() * getHeight(),
              box.getWidth() * getWidth(),
              box.getHeight() * getHeight());
      if (run != null && startsNewRun(run, rect)) {
        fill(g2, run);
        run = null;
      }
      if (run == null) {
        run = rect;
      } else {
        run.add(rect);
      }
    }
    fill(g2, run);
  }

  /** A box that is far above or below the current run, or behind it, belongs to a new line. */
  private static boolean startsNewRun(final Rectangle2D run, final Rectangle2D rect) {
    final double shift = Math.abs(rect.getCenterY() - run.getCenterY());
    return shift > NEW_LINE_SHIFT * Math.max(run.getHeight(), rect.getHeight())
        || rect.getMaxX() < run.getMinX();
  }

  private static void fill(final Graphics2D g2, final Rectangle2D run) {
    if (run != null) {
      g2.fill(run);
    }
  }
}
