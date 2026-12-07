package interface_adapter.add_to_shortlist;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.add_to_shortlist.AddToShortlistOutputData;

/**
 * Unit tests for the Add to Shortlist presenter.
 */
class AddToShortlistPresenterTest {

  @Test
  void testPrepareSuccessView() {
    AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
    AddToShortlistPresenter presenter = new AddToShortlistPresenter(viewModel);

    AddToShortlistOutputData outputData =
        new AddToShortlistOutputData("posting101", "Software Intern");

    presenter.prepareSuccessView(outputData);

    AddToShortlistState state = viewModel.getState();

    Assertions.assertEquals("posting101", state.getSavedPostingId());
    Assertions.assertEquals(
        "Software Intern added to shortlist.",
        state.getSuccessMessage());
    Assertions.assertEquals("", state.getErrorMessage());
  }

  @Test
  void testPrepareFailView() {
    AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
    AddToShortlistPresenter presenter = new AddToShortlistPresenter(viewModel);

    presenter.prepareSuccessView(
        new AddToShortlistOutputData("posting101", "Software Intern"));

    presenter.prepareFailView("This job posting is already saved.");

    AddToShortlistState state = viewModel.getState();

    Assertions.assertEquals("", state.getSavedPostingId());
    Assertions.assertEquals("", state.getSuccessMessage());
    Assertions.assertEquals(
        "This job posting is already saved.",
        state.getErrorMessage());
  }

  @Test
  void testViewModelNotifiesListeners() {
    AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
    AddToShortlistPresenter presenter = new AddToShortlistPresenter(viewModel);

    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    presenter.prepareSuccessView(
        new AddToShortlistOutputData("posting101", "Software Intern"));

    presenter.prepareFailView("Already saved.");

    Assertions.assertEquals(2, events.size());

    for (PropertyChangeEvent event : events) {
      Assertions.assertEquals(
          AddToShortlistViewModel.STATE_PROPERTY,
          event.getPropertyName());
    }

    Assertions.assertEquals(
        "posting101",
        ((AddToShortlistState) events.get(0).getNewValue())
            .getSavedPostingId());

    Assertions.assertEquals(
        "Already saved.",
        ((AddToShortlistState) events.get(1).getNewValue())
            .getErrorMessage());
  }

  @Test
  void testRemovedListenerReceivesNoFurtherEvents() {
    AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
    List<PropertyChangeEvent> events = new ArrayList<>();
    PropertyChangeListener listener = events::add;
    viewModel.addPropertyChangeListener(listener);

    AddToShortlistState first = new AddToShortlistState();
    viewModel.setState(first);
    Assertions.assertEquals(1, events.size());
    Assertions.assertSame(first, events.get(0).getNewValue());

    viewModel.removePropertyChangeListener(listener);
    AddToShortlistState second = new AddToShortlistState();
    second.setErrorMessage("Already saved.");
    viewModel.setState(second);

    Assertions.assertEquals(1, events.size());
    Assertions.assertSame(second, viewModel.getState());
  }

  @Test
  void presenterSchedulesUpdatesThroughUiExecutor() {
    AddToShortlistViewModel viewModel = new AddToShortlistViewModel();
    ArrayDeque<Runnable> uiTasks = new ArrayDeque<>();
    AddToShortlistPresenter presenter =
        new AddToShortlistPresenter(viewModel, uiTasks::add);

    presenter.prepareSuccessView(
        new AddToShortlistOutputData("posting101", "Software Intern"));

    Assertions.assertEquals("", viewModel.getState().getSavedPostingId());
    Assertions.assertEquals(1, uiTasks.size());

    uiTasks.remove().run();

    Assertions.assertEquals("posting101", viewModel.getState().getSavedPostingId());
    Assertions.assertEquals(
        "Software Intern added to shortlist.",
        viewModel.getState().getSuccessMessage());
  }
}
