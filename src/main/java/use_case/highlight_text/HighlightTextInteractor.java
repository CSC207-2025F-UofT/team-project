package use_case.highlight_text;

import entity.Annotation;
import entity.AnnotationPosition;
import entity.SelectedTextFormatter;
import entity.TextGlyph;
import entity.TextRange;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Toggles a highlight over the copyable text in a selected range of glyphs.
 *
 * <p>Only text that would be copied is highlighted: the range is trimmed so it starts
 * and ends on a glyph that produces text when copied, and a selection without such a
 * glyph is refused. A highlight therefore never covers only whitespace, breaks or
 * pieces of large math symbols.
 *
 * <p>Highlighting text that is already highlighted removes the highlight: if saved
 * highlights on the page contain the whole trimmed range, they are deleted instead of
 * a new one being saved. A selection that only partly overlaps a highlight adds a new one.
 */
public final class HighlightTextInteractor implements HighlightTextInputBoundary {
  /** Persistence for highlights. */
  private final HighlightTextDataAccessInterface annotationDataAccess;
  /** Source of positioned page text. */
  private final HighlightTextFileDataAccessInterface textDataAccess;
  /** Output boundary used to present results. */
  private final HighlightTextOutputBoundary output;
  /** Rules that decide what text a run of glyphs reads as. */
  private final SelectedTextFormatter formatter = new SelectedTextFormatter();

  /**
   * Creates the interactor.
   *
   * @param dataAccess persistence for highlights
   * @param textAccess source of positioned page text
   * @param outputBoundary output boundary
   */
  public HighlightTextInteractor(
      final HighlightTextDataAccessInterface dataAccess,
      final HighlightTextFileDataAccessInterface textAccess,
      final HighlightTextOutputBoundary outputBoundary) {
    this.annotationDataAccess = dataAccess;
    this.textDataAccess = textAccess;
    this.output = outputBoundary;
  }

  @Override
  public void highlight(final HighlightTextInputData inputData) {
    final String documentId = inputData.getDocumentId();
    final String filePath = inputData.getFilePath();
    final int page = inputData.getPage();
    if (isBlank(documentId) || isBlank(filePath)) {
      output.prepareFailView("No document is open.");
      return;
    }
    if (page < 1) {
      output.prepareFailView("page must be positive");
      return;
    }
    final List<TextGlyph> glyphs;
    try {
      glyphs = textDataAccess.getGlyphs(filePath, page);
    } catch (IOException | RuntimeException exception) {
      output.prepareFailView("Could not read the text on page " + page + ": "
          + exception.getMessage());
      return;
    }
    if (glyphs.isEmpty()) {
      output.prepareFailView("This page has no selectable text. It may be a scanned image.");
      return;
    }

    final int last = glyphs.size() - 1;
    int from = clamp(Math.min(inputData.getAnchorIndex(), inputData.getFocusIndex()), last);
    int to = clamp(Math.max(inputData.getAnchorIndex(), inputData.getFocusIndex()), last);
    while (from <= to && !formatter.isCopyable(glyphs.get(from))) {
      from++;
    }
    while (to >= from && !formatter.isCopyable(glyphs.get(to))) {
      to--;
    }
    if (from > to) {
      output.prepareFailView("Nothing to highlight: the selection contains no text.");
      return;
    }

    final List<TextGlyph> highlighted = glyphs.subList(from, to + 1);
    final String text = formatter.format(highlighted);
    try {
      final List<String> removedIds =
          removeHighlightsContaining(documentId, page, new TextRange(from, to));
      if (!removedIds.isEmpty()) {
        output.prepareSuccessView(
            HighlightTextOutputData.removed(removedIds, page, from, to, text));
        return;
      }
      final Annotation annotation =
          Annotation.highlight(
              documentId, page, boundsOf(highlighted), text, new TextRange(from, to));
      annotationDataAccess.save(annotation);
      output.prepareSuccessView(
          HighlightTextOutputData.added(annotation.getId(), page, from, to, text));
    } catch (RuntimeException exception) {
      final String message = exception.getMessage();
      output.prepareFailView(
          message == null || message.isEmpty() ? "Could not save the highlight." : message);
    }
  }

  /**
   * Deletes the saved highlights on a page that contain a glyph range.
   *
   * @return the identifiers of the deleted highlights, empty if none contained the range
   */
  private List<String> removeHighlightsContaining(
      final String documentId, final int page, final TextRange selected) {
    final List<String> removedIds = new ArrayList<>();
    for (Annotation annotation : annotationDataAccess.findByDocumentAndPage(documentId, page)) {
      final TextRange range = annotation.getTextRange();
      if (range != null && range.contains(selected)) {
        annotationDataAccess.deleteById(annotation.getId());
        removedIds.add(annotation.getId());
      }
    }
    return removedIds;
  }

  /**
   * Returns the smallest box, in page fractions, around the glyphs that have a box. The
   * highlight is drawn from its glyph range; the box records roughly where it is.
   */
  private static AnnotationPosition boundsOf(final List<TextGlyph> glyphs) {
    double left = Double.POSITIVE_INFINITY;
    double top = Double.POSITIVE_INFINITY;
    double right = Double.NEGATIVE_INFINITY;
    double bottom = Double.NEGATIVE_INFINITY;
    for (TextGlyph glyph : glyphs) {
      if (glyph.hasBox()) {
        left = Math.min(left, glyph.getX());
        top = Math.min(top, glyph.getY());
        right = Math.max(right, glyph.getX() + glyph.getWidth());
        bottom = Math.max(bottom, glyph.getY() + glyph.getHeight());
      }
    }
    if (left == Double.POSITIVE_INFINITY) {
      return new AnnotationPosition(null, null, null, null);
    }
    final double x = Math.max(0, left);
    final double y = Math.max(0, top);
    return new AnnotationPosition(x, y, positiveOrNull(right - x), positiveOrNull(bottom - y));
  }

  private static Double positiveOrNull(final double value) {
    return value > 0 ? value : null;
  }

  private static boolean isBlank(final String value) {
    return value == null || value.trim().isEmpty();
  }

  private static int clamp(final int index, final int last) {
    return Math.max(0, Math.min(index, last));
  }
}
