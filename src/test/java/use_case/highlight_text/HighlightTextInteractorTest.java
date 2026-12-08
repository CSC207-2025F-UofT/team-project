package use_case.highlight_text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Annotation;
import entity.TextGlyph;
import entity.TextGlyph.Kind;
import entity.TextRange;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class HighlightTextInteractorTest {
  /**
   * Glyphs for " ab cd": 0 space, 1 a, 2 b, 3 space, 4 c, 5 d, 6 private-use
   * piece of a math symbol, 7 line break.
   */
  private static final List<TextGlyph> PAGE =
      Arrays.asList(
          TextGlyph.separator(Kind.SPACE),
          TextGlyph.character("a", 0.10, 0.20, 0.01, 0.02),
          TextGlyph.character("b", 0.11, 0.20, 0.01, 0.02),
          TextGlyph.separator(Kind.SPACE),
          TextGlyph.character("c", 0.13, 0.20, 0.01, 0.02),
          TextGlyph.character("d", 0.14, 0.21, 0.01, 0.02),
          TextGlyph.character("", 0.15, 0.20, 0.01, 0.02),
          TextGlyph.separator(Kind.LINE_BREAK));

  private final RecordingStore store = new RecordingStore();
  private final RecordingOutput output = new RecordingOutput();

  private HighlightTextInteractor interactor(final List<TextGlyph> glyphs) {
    return new HighlightTextInteractor(store, (path, page) -> glyphs, output);
  }

  @Test
  void savesHighlightOfSelectedText() {
    interactor(PAGE).highlight(new HighlightTextInputData("doc-1", "/a.pdf", 2, 1, 5));

    assertNull(output.failure);
    assertEquals(1, store.saved.size());
    final Annotation saved = store.saved.get(0);
    assertEquals(Annotation.HIGHLIGHT_KIND, saved.getKind());
    assertEquals("doc-1", saved.getDocumentId());
    assertEquals(2, saved.getPage());
    assertEquals("ab cd", saved.getLatex());
    assertEquals(new TextRange(1, 5), saved.getTextRange());
    assertEquals(0.10, saved.getX(), 1e-9);
    assertEquals(0.20, saved.getY(), 1e-9);
    assertEquals(0.05, saved.getWidth(), 1e-9);
    assertEquals(0.03, saved.getHeight(), 1e-9);
    assertEquals(saved.getId(), output.success.getAnnotationId());
    assertEquals(2, output.success.getPage());
    assertEquals(1, output.success.getStartIndex());
    assertEquals(5, output.success.getEndIndex());
    assertEquals("ab cd", output.success.getText());
  }

  @Test
  void trimsRangeToCopyableTextAndAcceptsReversedSelection() {
    interactor(PAGE).highlight(new HighlightTextInputData("doc-1", "/a.pdf", 1, 99, -4));

    assertEquals(1, output.success.getStartIndex());
    assertEquals(5, output.success.getEndIndex());
    assertEquals(new TextRange(1, 5), store.saved.get(0).getTextRange());
  }

  @Test
  void refusesSelectionWithoutCopyableText() {
    interactor(PAGE).highlight(new HighlightTextInputData("doc-1", "/a.pdf", 1, 6, 7));

    assertTrue(output.failure.startsWith("Nothing to highlight"));
    assertTrue(store.saved.isEmpty());
    assertNull(output.success);
  }

  @Test
  void refusesPageWithoutText() {
    interactor(Collections.emptyList())
        .highlight(new HighlightTextInputData("doc-1", "/a.pdf", 1, 0, 0));

    assertTrue(output.failure.contains("no selectable text"));
    assertTrue(store.saved.isEmpty());
  }

  @Test
  void refusesWhenNoDocumentIsOpen() {
    interactor(PAGE).highlight(new HighlightTextInputData(null, "/a.pdf", 1, 1, 2));
    assertEquals("No document is open.", output.failure);

    interactor(PAGE).highlight(new HighlightTextInputData("doc-1", " ", 1, 1, 2));
    assertEquals("No document is open.", output.failure);
    assertTrue(store.saved.isEmpty());
  }

  @Test
  void refusesInvalidPage() {
    interactor(PAGE).highlight(new HighlightTextInputData("doc-1", "/a.pdf", 0, 1, 2));

    assertEquals("page must be positive", output.failure);
  }

  @Test
  void reportsUnreadablePdf() {
    new HighlightTextInteractor(
            store,
            (path, page) -> {
              throw new IOException("broken file");
            },
            output)
        .highlight(new HighlightTextInputData("doc-1", "/a.pdf", 3, 1, 2));

    assertEquals("Could not read the text on page 3: broken file", output.failure);
    assertTrue(store.saved.isEmpty());
  }

  @Test
  void reportsSaveFailure() {
    new HighlightTextInteractor(
            annotation -> {
              throw new IllegalStateException("disk full");
            },
            (path, page) -> PAGE,
            output)
        .highlight(new HighlightTextInputData("doc-1", "/a.pdf", 1, 1, 2));

    assertEquals("disk full", output.failure);
    assertNull(output.success);
  }

  /** Records saved annotations. */
  private static final class RecordingStore implements HighlightTextDataAccessInterface {
    private final List<Annotation> saved = new ArrayList<>();

    @Override
    public void save(final Annotation annotation) {
      saved.add(annotation);
    }
  }

  /** Records what the interactor presented. */
  private static final class RecordingOutput implements HighlightTextOutputBoundary {
    private HighlightTextOutputData success;
    private String failure;

    @Override
    public void prepareSuccessView(final HighlightTextOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(final String error) {
      failure = error;
    }
  }
}
