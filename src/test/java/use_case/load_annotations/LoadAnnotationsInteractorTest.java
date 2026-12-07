package use_case.load_annotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.Annotation;
import entity.AnnotationPosition;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoadAnnotationsInteractorTest {
  @Test
  void returnsSavedAnnotationsForRequestedDocument() {
    final Annotation saved =
        new Annotation(
            "annotation-1",
            "document-1",
            2,
            new AnnotationPosition(0.4, 0.5, null, null),
            "persisted note",
            "manual",
            null);
    final LoadAnnotationsInteractor interactor =
        new LoadAnnotationsInteractor(documentId -> Collections.singletonList(saved));

    final List<Annotation> result = interactor.loadForDocument("document-1");

    assertEquals(Collections.singletonList(saved), result);
  }

  @Test
  void rejectsBlankDocumentId() {
    final LoadAnnotationsInteractor interactor =
        new LoadAnnotationsInteractor(documentId -> Collections.emptyList());

    assertThrows(IllegalArgumentException.class, () -> interactor.loadForDocument(" "));
  }
}