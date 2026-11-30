package interface_adapter.view_shortlist;

import entity.JobPosting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.view_shortlist.ViewShortlistOutputBoundary;
import use_case.view_shortlist.ViewShortlistOutputData;

/** Presenter for the View Shortlist use case. */
public final class ViewShortlistPresenter implements ViewShortlistOutputBoundary {

  private final ViewShortlistViewModel viewModel;
  private final Executor ui;

  /** Creates a presenter using synchronous state updates. */
  public ViewShortlistPresenter(ViewShortlistViewModel viewModel) {
    this(viewModel, Runnable::run);
  }

  /** Creates a presenter using the supplied UI executor. */
  public ViewShortlistPresenter(ViewShortlistViewModel viewModel, Executor ui) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.ui = Objects.requireNonNull(ui);
  }

  @Override
  public void prepareSuccessView(ViewShortlistOutputData outputData) {
    List<ViewShortlistState.Row> rows = new ArrayList<>();

    for (JobPosting posting : outputData.getPostings()) {
      String location = posting.getLocation();

      if (location.isBlank()) {
        location = "Not specified";
      }

      rows.add(
          new ViewShortlistState.Row(
              posting.getStableId(),
              posting.getTitle(),
              posting.getCompany(),
              location,
              posting.getApplicationUrl()));
    }

    String message = "";
    if (rows.isEmpty()) {
      message = "No internship postings saved yet.";
    }

    ViewShortlistState state =
        new ViewShortlistState(rows, message, false, false);

    ui.execute(() -> viewModel.setState(state));
  }

  @Override
  public void prepareFailView(String errorMessage) {
    ViewShortlistState state =
        new ViewShortlistState(List.of(), errorMessage, false, true);

    ui.execute(() -> viewModel.setState(state));
  }
}
