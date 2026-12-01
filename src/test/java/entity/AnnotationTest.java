package entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import entity.Annotation;
import entity.AnnotationPosition;

class AnnotationTest {
  @Test
  void createsAnnotationWithGeneratedIdAndNullableCoordinates() {
    Annotation annotation =
        new Annotation(
          "document-1",
          2,
          new AnnotationPosition(null, 3.5, null, 4.5),
          "x^2",
          "manual",
          null);

    assertNotNull(annotation.getId());
    assertEquals("document-1", annotation.getDocumentId());
    assertEquals(2, annotation.getPage());
    assertNull(annotation.getX());
    assertEquals(3.5, annotation.getY());
    assertNull(annotation.getWidth());
    assertEquals(4.5, annotation.getHeight());
    assertEquals("x^2", annotation.getLatex());
    assertEquals("manual", annotation.getKind());
    assertNull(annotation.getRefersTo());
  }

  @Test
  void annotationsWithSameIdAreEqual() {
    Annotation first = createWithId("annotation-1");
    Annotation second = createWithId("annotation-1");
    Annotation different = createWithId("annotation-2");

    assertEquals(first, second);
    assertEquals(first.hashCode(), second.hashCode());
    assertNotEquals(first, different);
  }

  @Test
  void rejectsInvalidRequiredFieldsAndPage() {
    assertThrows(IllegalArgumentException.class, () -> createWithId(" "));
    assertThrows(
        IllegalArgumentException.class,
        () ->
          new Annotation(
            "", 1, new AnnotationPosition(0.0, 0.0, 1.0, 1.0), "x", "manual", null));
    assertThrows(
        IllegalArgumentException.class,
        () ->
          new Annotation(
            "document-1",
            0,
            new AnnotationPosition(0.0, 0.0, 1.0, 1.0),
            "x",
            "manual",
            null));
    assertThrows(
        IllegalArgumentException.class,
        () ->
          new Annotation(
            "document-1",
            1,
            new AnnotationPosition(0.0, 0.0, 1.0, 1.0),
            " ",
            "manual",
            null));
    assertThrows(
        IllegalArgumentException.class,
        () ->
          new Annotation(
            "document-1",
            1,
            new AnnotationPosition(0.0, 0.0, 1.0, 1.0),
            "x",
            "unknown",
            null));
  }

  @Test
  void rejectsNonFiniteCoordinates() {
    assertThrows(
        IllegalArgumentException.class,
        () ->
          new Annotation(
            "document-1",
            1,
            new AnnotationPosition(Double.NaN, 0.0, 1.0, 1.0),
            "x",
            "manual",
            null));
    assertThrows(
        IllegalArgumentException.class,
      () ->
        new Annotation(
            "document-1",
            1,
            new AnnotationPosition(0.0, 0.0, Double.POSITIVE_INFINITY, 1.0),
            "x",
            "manual",
            null));
  }

  private static Annotation createWithId(String id) {
    return new Annotation(
      id,
      "document-1",
      1,
      new AnnotationPosition(0.0, 0.0, 1.0, 1.0),
      "x",
      "manual",
      null);
  }
}