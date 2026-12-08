package use_case.highlight_text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Output data describing a highlight that was added, or highlights that were removed. */
public final class HighlightTextOutputData {
  /** Identifier of the added highlight, or null if highlights were removed. */
  private final String annotationId;
  /** Identifiers of the removed highlights, empty if a highlight was added. */
  private final List<String> removedAnnotationIds;
  /** One-based page number. */
  private final int page;
  /** Index of the first selected glyph. */
  private final int startIndex;
  /** Index of the last selected glyph. */
  private final int endIndex;
  /** The selected text, as it would be copied. */
  private final String text;

  private HighlightTextOutputData(
      final String id,
      final List<String> removedIds,
      final int pageNumber,
      final int start,
      final int end,
      final String selectedText) {
    this.annotationId = id;
    this.removedAnnotationIds = Collections.unmodifiableList(new ArrayList<>(removedIds));
    this.page = pageNumber;
    this.startIndex = start;
    this.endIndex = end;
    this.text = selectedText;
  }

  /**
   * Describes a highlight that was added.
   *
   * @param id identifier of the saved highlight
   * @param pageNumber one-based page number
   * @param start index of the first highlighted glyph
   * @param end index of the last highlighted glyph
   * @param highlightedText the highlighted text
   * @return the output data
   */
  public static HighlightTextOutputData added(
      final String id,
      final int pageNumber,
      final int start,
      final int end,
      final String highlightedText) {
    return new HighlightTextOutputData(
        id, Collections.emptyList(), pageNumber, start, end, highlightedText);
  }

  /**
   * Describes highlights that were removed because the selection was already highlighted.
   *
   * @param removedIds identifiers of the deleted highlights, not empty
   * @param pageNumber one-based page number
   * @param start index of the first selected glyph
   * @param end index of the last selected glyph
   * @param selectedText the selected text
   * @return the output data
   */
  public static HighlightTextOutputData removed(
      final List<String> removedIds,
      final int pageNumber,
      final int start,
      final int end,
      final String selectedText) {
    return new HighlightTextOutputData(null, removedIds, pageNumber, start, end, selectedText);
  }

  /** Returns whether highlights were removed rather than one added. */
  public boolean isRemoval() {
    return !removedAnnotationIds.isEmpty();
  }

  /** Returns the identifier of the added highlight, or null if highlights were removed. */
  public String getAnnotationId() {
    return annotationId;
  }

  /** Returns the identifiers of the removed highlights, empty if one was added. */
  public List<String> getRemovedAnnotationIds() {
    return removedAnnotationIds;
  }

  /** Returns the one-based page number. */
  public int getPage() {
    return page;
  }

  /** Returns the index of the first selected glyph. */
  public int getStartIndex() {
    return startIndex;
  }

  /** Returns the index of the last selected glyph. */
  public int getEndIndex() {
    return endIndex;
  }

  /** Returns the selected text. */
  public String getText() {
    return text;
  }
}
