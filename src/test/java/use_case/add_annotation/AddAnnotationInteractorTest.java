package use_case.add_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import entity.Annotation;
import use_case.add_annotation.AddAnnotationDataAccessInterface;
import use_case.add_annotation.AddAnnotationInputData;
import use_case.add_annotation.AddAnnotationInteractor;
import use_case.add_annotation.AddAnnotationOutputBoundary;
import use_case.add_annotation.AddAnnotationOutputData;
import use_case.add_annotation.AddAnnotationPositionInputData;

class AddAnnotationInteractorTest {
  @Test
  void savesAnnotationAndPresentsSuccess() {
    AtomicReference<Annotation> saved = new AtomicReference<>();
    RecordingOutput output = new RecordingOutput();
    AddAnnotationInteractor interactor = new AddAnnotationInteractor(saved::set, output);

    interactor.addAnnotation(
        new AddAnnotationInputData(
          "document-1",
          2,
          new AddAnnotationPositionInputData(1.0, 2.0, 3.0, 4.0),
          "x^2",
          "manual",
          null));

    assertNotNull(saved.get());
    assertEquals("document-1", saved.get().getDocumentId());
    assertEquals(2, saved.get().getPage());
    assertEquals("x^2", saved.get().getLatex());
    assertNotNull(saved.get().getId());
    assertEquals(saved.get().getId(), output.success.getAnnotationId());
    assertNull(output.failure);
  }

  @Test
  void reportsValidationFailureWithoutSaving() {
    AtomicReference<Annotation> saved = new AtomicReference<>();
    RecordingOutput output = new RecordingOutput();
    AddAnnotationInteractor interactor = new AddAnnotationInteractor(saved::set, output);

    interactor.addAnnotation(
        new AddAnnotationInputData(
          "document-1",
          0,
          new AddAnnotationPositionInputData(1.0, 2.0, 3.0, 4.0),
          "x^2",
          "manual",
          null));

    assertNull(saved.get());
    assertNull(output.success);
    assertEquals("page must be positive", output.failure);
  }

  @Test
  void savesNoteWithMarkedMath() {
    AtomicReference<Annotation> saved = new AtomicReference<>();
    RecordingOutput output = new RecordingOutput();
    AddAnnotationInteractor interactor = new AddAnnotationInteractor(saved::set, output);

    interactor.addAnnotation(noteSaying("Costs $5, and \\(x^2\\) grows"));

    assertEquals("Costs $5, and \\(x^2\\) grows", saved.get().getLatex());
    assertNotNull(output.success);
    assertNull(output.failure);
  }

  @Test
  void rejectsUnclosedMathWithoutSaving() {
    AtomicReference<Annotation> saved = new AtomicReference<>();
    RecordingOutput output = new RecordingOutput();
    AddAnnotationInteractor interactor = new AddAnnotationInteractor(saved::set, output);

    interactor.addAnnotation(noteSaying("Area is \\(\\pi r^2"));

    assertNull(saved.get());
    assertNull(output.success);
    assertEquals(
        "Math started with \\( is never closed. Add \\) after it.", output.failure);
  }

  private static AddAnnotationInputData noteSaying(String content) {
    return new AddAnnotationInputData(
        "document-1",
        1,
        new AddAnnotationPositionInputData(0.5, 0.5, null, null),
        content,
        "manual",
        null);
  }

  @Test
  void reportsDataAccessFailure() {
    RecordingOutput output = new RecordingOutput();
    AddAnnotationDataAccessInterface dataAccess =
        annotation -> {
          throw new RuntimeException("database unavailable");
        };
    AddAnnotationInteractor interactor = new AddAnnotationInteractor(dataAccess, output);

    interactor.addAnnotation(
        new AddAnnotationInputData(
          "document-1",
          1,
          new AddAnnotationPositionInputData(1.0, 2.0, 3.0, 4.0),
          "x^2",
          "manual",
          null));

    assertNull(output.success);
    assertEquals("database unavailable", output.failure);
  }

  private static final class RecordingOutput implements AddAnnotationOutputBoundary {
    private AddAnnotationOutputData success;
    private String failure;

    @Override
    public void prepareSuccessView(AddAnnotationOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String error) {
      failure = error;
    }
  }
}