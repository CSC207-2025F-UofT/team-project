package interface_adapter.Annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Annotation;
import java.beans.PropertyChangeEvent;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import use_case.add_annotation.AddAnnotationOutputData;

class AnnotationPresenterTest {
  @Test
  void successUpdatesViewModelAndPublishesStateChange() {
    AnnotationViewModel viewModel = new AnnotationViewModel();
    AnnotationPresenter presenter = new AnnotationPresenter(viewModel);
    AtomicReference<PropertyChangeEvent> event = new AtomicReference<>();
    viewModel.addPropertyChangeListener(event::set);
    Annotation annotation = createAnnotation("annotation-1");

    presenter.prepareSuccessView(new AddAnnotationOutputData(annotation));

    assertEquals("Annotation saved: annotation-1", viewModel.getMessage());
    assertTrue(viewModel.isSuccess());
    assertNotNull(event.get());
    assertEquals(AnnotationViewModel.STATE_PROPERTY, event.get().getPropertyName());
    AnnotationViewModel.AnnotationState state =
        (AnnotationViewModel.AnnotationState) event.get().getNewValue();
    assertEquals(viewModel.getMessage(), state.getMessage());
    assertTrue(state.isSuccess());
  }

  @Test
  void failureUpdatesViewModelAndUsesFallbackForNullMessage() {
    AnnotationViewModel viewModel = new AnnotationViewModel();
    AnnotationPresenter presenter = new AnnotationPresenter(viewModel);

    presenter.prepareFailView(null);

    assertEquals("Unable to save annotation.", viewModel.getMessage());
    assertFalse(viewModel.isSuccess());
  }

  private static Annotation createAnnotation(String id) {
    return new Annotation(id, "document-1", 1, null, null, null, null, "x^2", "manual", null);
  }
}