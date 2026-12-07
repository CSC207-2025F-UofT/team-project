package interface_adapter.ai_resume_tailor;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Unit tests for the AI resume tailoring view model. */
class TailorResumeViewModelTest {

  @Test
  void testInitialState() {
    TailorResumeViewModel viewModel = new TailorResumeViewModel();

    TailorResumeState state = viewModel.getState();

    Assertions.assertTrue(state.getResult().isEmpty());
    Assertions.assertEquals(
        "Select a resume to begin.", state.getMessage());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertFalse(state.isError());
  }

  @Test
  void testStateUpdateNotifiesListener() {
    TailorResumeViewModel viewModel = new TailorResumeViewModel();
    AtomicReference<PropertyChangeEvent> received =
        new AtomicReference<>();

    viewModel.addPropertyChangeListener(received::set);

    TailorResumeState loading =
        new TailorResumeState(
            null, "Analyzing resume...", true, false);

    viewModel.setState(loading);

    Assertions.assertSame(loading, viewModel.getState());
    Assertions.assertNotNull(received.get());
    Assertions.assertEquals(
        TailorResumeViewModel.STATE_PROPERTY,
        received.get().getPropertyName());
    Assertions.assertSame(
        loading, received.get().getNewValue());
  }

  @Test
  void testRemovePropertyChangeListener() {
    TailorResumeViewModel viewModel = new TailorResumeViewModel();
    AtomicInteger notificationCount = new AtomicInteger();

    PropertyChangeListener listener =
        event -> notificationCount.incrementAndGet();

    viewModel.addPropertyChangeListener(listener);

    viewModel.setState(
        new TailorResumeState(
            null, "Analyzing...", true, false));

    Assertions.assertEquals(1, notificationCount.get());

    viewModel.removePropertyChangeListener(listener);

    viewModel.setState(
        new TailorResumeState(
            null, "Analysis complete.", false, false));

    Assertions.assertEquals(1, notificationCount.get());
    Assertions.assertEquals(
        "Analysis complete.", viewModel.getState().getMessage());
  }

  @Test
  void testRejectsNullState() {
    TailorResumeViewModel viewModel = new TailorResumeViewModel();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> viewModel.setState(null));

    Assertions.assertEquals(
        "Select a resume to begin.",
        viewModel.getState().getMessage());
  }
}