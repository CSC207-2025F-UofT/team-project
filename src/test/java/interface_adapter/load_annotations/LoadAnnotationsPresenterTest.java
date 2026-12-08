package interface_adapter.load_annotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import use_case.load_annotations.LoadAnnotationsOutputData;
import use_case.load_annotations.LoadAnnotationsOutputData.AnnotationData;

class LoadAnnotationsPresenterTest {
  @Test
  void preservesSavedAnnotationIdInViewState() {
    final LoadAnnotationsViewModel viewModel = new LoadAnnotationsViewModel();
    final LoadAnnotationsPresenter presenter = new LoadAnnotationsPresenter(viewModel);
    final AnnotationData savedAnnotation =
        new AnnotationData(
            "annotation-1",
            "document-1",
            2,
            0.25,
            0.5,
            null,
            null,
            "saved note",
            "manual",
            null);

    presenter.prepareSuccessView(
        new LoadAnnotationsOutputData("document-1", Collections.singletonList(savedAnnotation)));

    final LoadAnnotationsViewModelState state = viewModel.getState();
    assertTrue(state.isSuccess());
    assertEquals("document-1", state.getDocumentId());
    assertEquals("annotation-1", state.getAnnotations().get(0).getId());
    assertEquals(2, state.getAnnotations().get(0).getPage());
  }

  @Test
  void marksHighlightsAndKeepsTheirGlyphRange() {
    final LoadAnnotationsViewModel viewModel = new LoadAnnotationsViewModel();
    final AnnotationData highlight =
        new AnnotationData(
            "highlight-1", "document-1", 3, 0.1, 0.2, 0.3, 0.02, "a group", "highlight", null,
            4, 10);
    final AnnotationData note =
        new AnnotationData(
            "note-1", "document-1", 3, 0.5, 0.5, null, null, "a note", "manual", null);

    new LoadAnnotationsPresenter(viewModel)
        .prepareSuccessView(
            new LoadAnnotationsOutputData("document-1", Arrays.asList(highlight, note)));

    final LoadAnnotationsViewModelState.AnnotationState loaded =
        viewModel.getState().getAnnotations().get(0);
    assertTrue(loaded.isHighlight());
    assertEquals(4, loaded.getStartGlyph());
    assertEquals(10, loaded.getEndGlyph());
    assertEquals("a group", loaded.getLatex());
    assertFalse(viewModel.getState().getAnnotations().get(1).isHighlight());
  }
}
