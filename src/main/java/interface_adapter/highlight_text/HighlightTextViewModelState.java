package interface_adapter.highlight_text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable result of a highlight request: a highlight was added, highlights were
 * removed because the text was already highlighted, or the request failed.
 */
public final class HighlightTextViewModelState {
  /** Whether the request succeeded. */
  private final boolean success;
  /** Status or failure message. */
  private final String message;
  /** Identifier of the added highlight, or null if none was added. */
  private final String annotationId;
  /** Identifiers of the removed highlights, empty if none were removed. */
  private final List<String> removedAnnotationIds;
  /** One-based page of the highlight. */
  private final int page;
  /** Index of the first highlighted glyph. */
  private final int startIndex;
  /** Index of the last highlighted glyph. */
  private final int endIndex;
  /** The highlighted text, empty on failure. */
  private final String text;

  /**
   * Creates the state.
   *
   * @param saved whether the request succeeded
   * @param statusMessage status or failure message
   * @param id identifier of the added highlight, or null if none was added
   * @param removedIds identifiers of the removed highlights, empty if none were removed
   * @param pageNumber one-based page of the highlight
   * @param start index of the first highlighted glyph
   * @param end index of the last highlighted glyph
   * @param highlightedText the highlighted text, empty on failure
   */
  public HighlightTextViewModelState(
      final boolean saved,
      final String statusMessage,
      final String id,
      final List<String> removedIds,
      final int pageNumber,
      final int start,
      final int end,
      final String highlightedText) {
    this.success = saved;
    this.message = statusMessage;
    this.annotationId = id;
    this.removedAnnotationIds = Collections.unmodifiableList(new ArrayList<>(removedIds));
    this.page = pageNumber;
    this.startIndex = start;
    this.endIndex = end;
    this.text = highlightedText;
  }

  /** Returns whether the request succeeded. */
  public boolean isSuccess() {
    return success;
  }

  /** Returns the status or failure message. */
  public String getMessage() {
    return message;
  }

  /** Returns the identifier of the added highlight, or null if none was added. */
  public String getAnnotationId() {
    return annotationId;
  }

  /** Returns the identifiers of the removed highlights, empty if none were removed. */
  public List<String> getRemovedAnnotationIds() {
    return removedAnnotationIds;
  }

  /** Returns the one-based page of the highlight. */
  public int getPage() {
    return page;
  }

  /** Returns the index of the first highlighted glyph. */
  public int getStartIndex() {
    return startIndex;
  }

  /** Returns the index of the last highlighted glyph. */
  public int getEndIndex() {
    return endIndex;
  }

  /** Returns the highlighted text, empty on failure. */
  public String getText() {
    return text;
  }
}
