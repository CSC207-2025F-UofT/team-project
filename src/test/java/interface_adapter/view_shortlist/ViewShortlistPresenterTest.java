package interface_adapter.view_shortlist;

import entity.JobPosting;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.view_shortlist.ViewShortlistOutputData;

/** Unit tests for the View Shortlist presenter and view model. */
class ViewShortlistPresenterTest {

  private static JobPosting createPosting(String id, String location) {
    return new JobPosting.Builder("greenhouse", "example", id)
        .title("Software Engineering Intern")
        .company("Example Company")
        .location(location)
        .applicationUrl("https://example.com/jobs/" + id)
        .build();
  }

  @Test
  void testSuccessfulRetrieval() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ViewShortlistPresenter presenter = new ViewShortlistPresenter(viewModel);

    JobPosting posting = createPosting("101", "Toronto");

    presenter.prepareSuccessView(new ViewShortlistOutputData(List.of(posting)));

    ViewShortlistState state = viewModel.getState();

    Assertions.assertFalse(state.isError());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertEquals("", state.getMessage());
    Assertions.assertEquals(1, state.getRows().size());

    ViewShortlistState.Row row = state.getRows().get(0);

    Assertions.assertEquals(posting.getStableId(), row.getId());
    Assertions.assertEquals(posting.getTitle(), row.getTitle());
    Assertions.assertEquals(posting.getCompany(), row.getCompany());
    Assertions.assertEquals("Toronto", row.getLocation());
    Assertions.assertEquals(posting.getApplicationUrl(), row.getApplicationUrl());
  }

  @Test
  void testMissingLocation() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ViewShortlistPresenter presenter = new ViewShortlistPresenter(viewModel);

    JobPosting posting = createPosting("101", "");

    presenter.prepareSuccessView(new ViewShortlistOutputData(List.of(posting)));

    Assertions.assertEquals(
        "Not specified", viewModel.getState().getRows().get(0).getLocation());
  }

  @Test
  void testEmptyShortlist() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ViewShortlistPresenter presenter = new ViewShortlistPresenter(viewModel);

    presenter.prepareSuccessView(new ViewShortlistOutputData(List.of()));

    ViewShortlistState state = viewModel.getState();

    Assertions.assertTrue(state.getRows().isEmpty());
    Assertions.assertFalse(state.isError());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertEquals("No internship postings saved yet.", state.getMessage());
  }

  @Test
  void testFailureClearsPreviousResults() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ViewShortlistPresenter presenter = new ViewShortlistPresenter(viewModel);

    presenter.prepareSuccessView(
        new ViewShortlistOutputData(List.of(createPosting("101", "Toronto"))));

    presenter.prepareFailView("Could not load your shortlist. Try again.");

    ViewShortlistState state = viewModel.getState();

    Assertions.assertTrue(state.getRows().isEmpty());
    Assertions.assertTrue(state.isError());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertEquals("Could not load your shortlist. Try again.", state.getMessage());
  }

  @Test
  void testRemovedListenerReceivesNoFurtherEvents() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    List<PropertyChangeEvent> events = new ArrayList<>();
    PropertyChangeListener listener = events::add;
    viewModel.addPropertyChangeListener(listener);

    ViewShortlistState first = new ViewShortlistState(List.of(), "Loading...", true, false);
    viewModel.setState(first);
    Assertions.assertEquals(1, events.size());
    Assertions.assertSame(first, events.get(0).getNewValue());

    viewModel.removePropertyChangeListener(listener);
    ViewShortlistState second = new ViewShortlistState(List.of(), "Loaded.", false, false);
    viewModel.setState(second);

    Assertions.assertEquals(1, events.size());
    Assertions.assertSame(second, viewModel.getState());
  }

  @Test
  void testViewModelNotifiesListeners() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ViewShortlistPresenter presenter = new ViewShortlistPresenter(viewModel);

    List<PropertyChangeEvent> events = new ArrayList<>();
    viewModel.addPropertyChangeListener(events::add);

    presenter.prepareSuccessView(new ViewShortlistOutputData(List.of()));
    presenter.prepareFailView("Storage unavailable.");

    Assertions.assertEquals(2, events.size());

    for (PropertyChangeEvent event : events) {
      Assertions.assertEquals(
          ViewShortlistViewModel.STATE_PROPERTY, event.getPropertyName());
    }

    ViewShortlistState firstState =
        (ViewShortlistState) events.get(0).getNewValue();

    ViewShortlistState secondState =
        (ViewShortlistState) events.get(1).getNewValue();

    Assertions.assertFalse(firstState.isError());
    Assertions.assertTrue(secondState.isError());
    Assertions.assertEquals("Storage unavailable.", secondState.getMessage());
  }

  @Test
  void testPresenterSchedulesUpdatesThroughUiExecutor() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ArrayDeque<Runnable> uiTasks = new ArrayDeque<>();

    ViewShortlistPresenter presenter =
        new ViewShortlistPresenter(viewModel, uiTasks::add);

    presenter.prepareSuccessView(
        new ViewShortlistOutputData(List.of(createPosting("101", "Toronto"))));

    Assertions.assertTrue(viewModel.getState().getRows().isEmpty());
    Assertions.assertEquals(1, uiTasks.size());

    uiTasks.remove().run();

    Assertions.assertEquals(1, viewModel.getState().getRows().size());
    Assertions.assertEquals(
        "Toronto", viewModel.getState().getRows().get(0).getLocation());
  }
}
