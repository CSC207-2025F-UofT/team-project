package interface_adapter.select_text;

import java.util.Collections;
import java.util.List;

/** The selectable text of one page, as boxes indexed in reading order. */
public final class TextLayerViewModelState {
  /**
   * What the view needs to know about one glyph: where it is, whether it can be
   * selected, and whether it ends a line. Coordinates are page fractions.
   */
  public static final class TextBox {
    /** Left edge as a page fraction. */
    private final double x;
    /** Top edge as a page fraction. */
    private final double y;
    /** Width as a page fraction. */
    private final double width;
    /** Height as a page fraction. */
    private final double height;
    /** Whether the glyph occupies an area that can be hit and highlighted. */
    private final boolean selectable;
    /** Whether the glyph is a line or paragraph break. */
    private final boolean lineBreak;

    /**
     * Creates a text box.
     *
     * @param left left edge
     * @param top top edge
     * @param boxWidth width
     * @param boxHeight height
     * @param canSelect whether the glyph can be hit and highlighted
     * @param isLineBreak whether the glyph is a line or paragraph break
     */
    public TextBox(
        final double left,
        final double top,
        final double boxWidth,
        final double boxHeight,
        final boolean canSelect,
        final boolean isLineBreak) {
      this.x = left;
      this.y = top;
      this.width = boxWidth;
      this.height = boxHeight;
      this.selectable = canSelect;
      this.lineBreak = isLineBreak;
    }

    /** @return the left edge as a page fraction */
    public double getX() {
      return x;
    }

    /** @return the top edge as a page fraction */
    public double getY() {
      return y;
    }

    /** @return the width as a page fraction */
    public double getWidth() {
      return width;
    }

    /** @return the height as a page fraction */
    public double getHeight() {
      return height;
    }

    /** @return whether the glyph can be hit and highlighted */
    public boolean isSelectable() {
      return selectable;
    }

    /** @return whether the glyph is a line or paragraph break */
    public boolean isLineBreak() {
      return lineBreak;
    }
  }

  /** Path of the PDF. */
  private final String filePath;
  /** One-based page number. */
  private final int page;
  /** Glyph boxes; the list index is the glyph index used for copying. */
  private final List<TextBox> boxes;

  /**
   * Creates the state.
   *
   * @param path path of the PDF
   * @param pageNumber one-based page number
   * @param glyphBoxes glyph boxes in reading order
   */
  public TextLayerViewModelState(
      final String path, final int pageNumber, final List<TextBox> glyphBoxes) {
    this.filePath = path;
    this.page = pageNumber;
    this.boxes = Collections.unmodifiableList(glyphBoxes);
  }

  /** @return the path of the PDF */
  public String getFilePath() {
    return filePath;
  }

  /** @return the one-based page number */
  public int getPage() {
    return page;
  }

  /** @return the glyph boxes in reading order */
  public List<TextBox> getBoxes() {
    return boxes;
  }

  /** @return whether the page has any selectable text */
  public boolean hasSelectableText() {
    for (TextBox box : boxes) {
      if (box.isSelectable()) {
        return true;
      }
    }
    return false;
  }
}
