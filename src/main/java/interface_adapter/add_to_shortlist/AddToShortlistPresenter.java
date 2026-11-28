package interface_adapter.add_to_shortlist;

import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.add_to_shortlist.AddToShortlistOutputBoundary;
import use_case.add_to_shortlist.AddToShortlistOutputData;

/** Presenter for the Add to Shortlist use case. */
public class AddToShortlistPresenter implements AddToShortlistOutputBoundary {

  private final AddToShortlistViewModel viewModel;
  private final Executor ui;

  /** Constructs a presenter for synchronous callers and existing tests. */
  public AddToShortlistPresenter(AddToShortlistViewModel viewModel) {
    this(viewModel, Runnable::run);
  }

  /** Constructs a presenter that publishes updates through the supplied UI executor. */
  public AddToShortlistPresenter(AddToShortlistViewModel viewModel, Executor ui) {
    this.viewModel = Objects.requireNonNull(viewModel);
    this.ui = Objects.requireNonNull(ui);
  }

  @Override
  public void prepareSuccessView(AddToShortlistOutputData outputData) {
    ui.execute(
        () -> {
          AddToShortlistState state = new AddToShortlistState();
          state.setSavedPostingId(outputData.getPostingId());
          state.setSuccessMessage(outputData.getPostingTitle() + " added to shortlist.");
          viewModel.setState(state);
        });
  }

  @Override
  public void prepareFailView(String errorMessage) {
    ui.execute(
        () -> {
          AddToShortlistState state = new AddToShortlistState();
          state.setErrorMessage(errorMessage);
          viewModel.setState(state);
        });
  }
}