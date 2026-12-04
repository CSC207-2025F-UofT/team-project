package interface_adapter.remove_from_shortlist;

import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.ArrayDeque;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import use_case.remove_from_shortlist.RemoveFromShortlistOutputData;

/** Unit tests for the Remove from Shortlist presenter. */
class RemoveFromShortlistPresenterTest {

  private static ViewShortlistState.Row createRow(
      String id, String title) {
    return new ViewShortlistState.Row(
        id,
        title,
        "Example Company",
        "Toronto",
        "https://example.com/jobs/" + id);
  }

  @Test
  void testSuccessfulRemovalPreservesOtherRows() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    ViewShortlistState.Row first = createRow("101", "Software Intern");
    ViewShortlistState.Row second = createRow("102", "Data Intern");

    viewModel.setState(new ViewShortlistState(
        List.of(first, second), "", false, false));

    RemoveFromShortlistPresenter presenter =
        new RemoveFromShortlistPresenter(viewModel);

    presenter.prepareSuccessView(
        new RemoveFromShortlistOutputData("101", "Software Intern"));

    ViewShortlistState state = viewModel.getState();

    Assertions.assertEquals(1, state.getRows().size());
    Assertions.assertEquals("102", state.getRows().get(0).getId());
    Assertions.assertEquals(
        "Software Intern removed from shortlist.", state.getMessage());
    Assertions.assertFalse(state.isLoading());
    Assertions.assertFalse(state.isError());
  }

  @Test
  void testRemovingLastPosting() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    viewModel.setState(new ViewShortlistState(
        List.of(createRow("101", "Software Intern")),
        "",
        false,
        false));

    RemoveFromShortlistPresenter presenter =
        new RemoveFromShortlistPresenter(viewModel);

    presenter.prepareSuccessView(
        new RemoveFromShortlistOutputData("101", "Software Intern"));

    ViewShortlistState state = viewModel.getState();

    Assertions.assertTrue(state.getRows().isEmpty());
    Assertions.assertEquals(
        "Software Intern removed from shortlist.", state.getMessage());
    Assertions.assertFalse(state.isError());
  }

  @Test
  void testFailedRemovalPreservesExistingRows() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    viewModel.setState(new ViewShortlistState(
        List.of(createRow("101", "Software Intern")),
        "",
        false,
        false));

    RemoveFromShortlistPresenter presenter =
        new RemoveFromShortlistPresenter(viewModel);

    presenter.prepareFailView(
        "This job posting is not in your shortlist.");

    ViewShortlistState state = viewModel.getState();

    Assertions.assertEquals(1, state.getRows().size());
    Assertions.assertEquals("101", state.getRows().get(0).getId());
    Assertions.assertEquals(
        "This job posting is not in your shortlist.",
        state.getMessage());
    Assertions.assertTrue(state.isError());
    Assertions.assertFalse(state.isLoading());
  }

  @Test
  void testPresenterSchedulesUpdatesThroughUiExecutor() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();
    ArrayDeque<Runnable> uiTasks = new ArrayDeque<>();

    viewModel.setState(new ViewShortlistState(
        List.of(createRow("101", "Software Intern")),
        "",
        false,
        false));

    RemoveFromShortlistPresenter presenter =
        new RemoveFromShortlistPresenter(viewModel, uiTasks::add);

    presenter.prepareSuccessView(
        new RemoveFromShortlistOutputData("101", "Software Intern"));

    // The UI state must not change before the scheduled task runs.
    Assertions.assertEquals(1, viewModel.getState().getRows().size());
    Assertions.assertEquals(1, uiTasks.size());

    uiTasks.remove().run();

    Assertions.assertTrue(viewModel.getState().getRows().isEmpty());
    Assertions.assertEquals(
        "Software Intern removed from shortlist.",
        viewModel.getState().getMessage());

    presenter.prepareFailView("Storage unavailable.");

    Assertions.assertFalse(viewModel.getState().isError());
    Assertions.assertEquals(1, uiTasks.size());

    uiTasks.remove().run();

    Assertions.assertTrue(viewModel.getState().isError());
    Assertions.assertEquals(
        "Storage unavailable.", viewModel.getState().getMessage());
  }

  @Test
  void testNullDependencies() {
    ViewShortlistViewModel viewModel = new ViewShortlistViewModel();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new RemoveFromShortlistPresenter(null));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> new RemoveFromShortlistPresenter(viewModel, null));
  }
}