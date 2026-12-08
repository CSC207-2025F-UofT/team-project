package use_case.load_annotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import entity.Annotation;
import entity.AnnotationPosition;
import entity.TextRange;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class LoadAnnotationsInteractorTest {
  @Test
  void presentsSavedAnnotationsForRequestedDocument() {
    final Annotation saved =
        new Annotation(
            "annotation-1",
            "document-1",
            2,
            new AnnotationPosition(0.4, 0.5, null, null),
            "persisted note",
            "manual",
            null);
    final RecordingOutput output = new RecordingOutput();
    final LoadAnnotationsInteractor interactor =
        new LoadAnnotationsInteractor(
            documentId -> Collections.singletonList(saved), output);

    interactor.loadAnnotations("document-1");

    assertEquals("document-1", output.outputData.getDocumentId());
    assertEquals(1, output.outputData.getAnnotations().size());
    assertEquals("annotation-1", output.outputData.getAnnotations().get(0).getId());
    assertEquals("document-1", output.outputData.getAnnotations().get(0).getDocumentId());
    assertEquals(2, output.outputData.getAnnotations().get(0).getPage());
    assertEquals(0.4, output.outputData.getAnnotations().get(0).getX());
    assertEquals(0.5, output.outputData.getAnnotations().get(0).getY());
    assertEquals("persisted note", output.outputData.getAnnotations().get(0).getLatex());
    assertNull(output.error);
    interactor.loadAnnotations(" ");
    assertEquals("documentId must not be blank", output.error);
    assertNull(output.outputData);
  }

  @Test
  void presentsGlyphRangeOfSavedHighlights() {
    final Annotation highlight =
        Annotation.highlight(
            "document-1",
            1,
            new AnnotationPosition(0.1, 0.2, 0.3, 0.02),
            "a group",
            new TextRange(4, 10));
    final Annotation note =
        new Annotation(
            "document-1", 1, new AnnotationPosition(0.5, 0.5, null, null), "n", "manual", null);
    final RecordingOutput output = new RecordingOutput();

    new LoadAnnotationsInteractor(documentId -> Arrays.asList(highlight, note), output)
        .loadAnnotations("document-1");

    final LoadAnnotationsOutputData.AnnotationData loadedHighlight =
        output.outputData.getAnnotations().get(0);
    assertEquals("highlight", loadedHighlight.getKind());
    assertEquals("a group", loadedHighlight.getLatex());
    assertEquals(4, loadedHighlight.getStartGlyph());
    assertEquals(10, loadedHighlight.getEndGlyph());
    assertNull(output.outputData.getAnnotations().get(1).getStartGlyph());
    assertNull(output.outputData.getAnnotations().get(1).getEndGlyph());
  }

  private static final class RecordingOutput implements LoadAnnotationsOutputBoundary {
    private LoadAnnotationsOutputData outputData;
    private String error;

    @Override
    public void prepareSuccessView(final LoadAnnotationsOutputData result) {
      outputData = result;
    }

    @Override
    public void prepareFailView(final String documentId, final String message) {
      outputData = null;
      error = message;
    }
  }
}