package interface_adapter.remove_from_shortlist;

import interface_adapter.view_shortlist.ViewShortlistState;
import interface_adapter.view_shortlist.ViewShortlistViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.remove_from_shortlist.RemoveFromShortlistOutputBoundary;
import use_case.remove_from_shortlist.RemoveFromShortlistOutputData;

/** Presenter for the Remove from Shortlist use case. */
public final class RemoveFromShortlistPresenter
    implements RemoveFromShortlistOutputBoundary {

  private final ViewShortlistViewModel viewModel;
  private final Executor ui;

  /** Creates a presenter using synchronous state updates. */
  public RemoveFromShortlistPresenter(ViewShortlistViewModel viewModel) {
    this(viewModel, Runnable::run);
  }

  /** Creates a presenter using the supplied UI executor. */
  public RemoveFromShortlistPresenter(
      ViewShortlistViewModel viewModel, Executor ui) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.ui = Objects.requireNonNull(ui);
  }

  @Override
  public void prepareSuccessView(RemoveFromShortlistOutputData outputData) {
    ui.execute(() -> {
      List<ViewShortlistState.Row> remaining = new ArrayList<>();

      for (ViewShortlistState.Row row : viewModel.getState().getRows()) {
        if (!row.getId().equals(outputData.getPostingId())) {
          remaining.add(row);
        }
      }

      String message = outputData.getPostingTitle()
          + " removed from shortlist.";

      viewModel.setState(
          new ViewShortlistState(remaining, message, false, false));
    });
  }

  @Override
  public void prepareFailView(String errorMessage) {
    ui.execute(() -> {
      ViewShortlistState current = viewModel.getState();

      viewModel.setState(
          new ViewShortlistState(
              current.getRows(), errorMessage, false, true));
    });
  }
}