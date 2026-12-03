package interface_adapter.add_annotation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.beans.PropertyChangeEvent;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import interface_adapter.add_annotation.AddAnnotationPresenter;
import interface_adapter.add_annotation.AddAnnotationViewModelState;
import interface_adapter.add_annotation.AddAnnotationViewModel;
import use_case.add_annotation.AddAnnotationOutputData;

class AddAnnotationPresenterTest {
  @Test
  void successUpdatesViewModelAndPublishesStateChange() {
    AddAnnotationViewModel viewModel = new AddAnnotationViewModel();
    AddAnnotationPresenter presenter = new AddAnnotationPresenter(viewModel);
    AtomicReference<PropertyChangeEvent> event = new AtomicReference<>();
    viewModel.addPropertyChangeListener(event::set);
    presenter.prepareSuccessView(new AddAnnotationOutputData("annotation-1"));

    assertEquals("Annotation saved: annotation-1", viewModel.getMessage());
    assertTrue(viewModel.isSuccess());
    assertNotNull(event.get());
    assertEquals(AddAnnotationViewModel.STATE_PROPERTY, event.get().getPropertyName());
    AddAnnotationViewModelState state = (AddAnnotationViewModelState) event.get().getNewValue();
    assertEquals(viewModel.getMessage(), state.getMessage());
    assertTrue(state.isSuccess());
  }

  @Test
  void failureUpdatesViewModelAndUsesFallbackForNullMessage() {
    AddAnnotationViewModel viewModel = new AddAnnotationViewModel();
    AddAnnotationPresenter presenter = new AddAnnotationPresenter(viewModel);

    presenter.prepareFailView(null);

    assertEquals("Unable to save annotation.", viewModel.getMessage());
    assertFalse(viewModel.isSuccess());
  }
}