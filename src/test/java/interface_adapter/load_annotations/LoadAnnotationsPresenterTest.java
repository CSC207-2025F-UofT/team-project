package interface_adapter.load_annotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}