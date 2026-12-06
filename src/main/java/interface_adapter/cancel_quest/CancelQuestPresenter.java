package interface_adapter.cancel_quest;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.cancel_quest.CancelQuestOutputBoundary;
import use_case.cancel_quest.CancelQuestOutputData;

/** Shows whether cancelling a quest worked. */
public class CancelQuestPresenter implements CancelQuestOutputBoundary {

  private final DashboardViewModel viewModel;

  /** Creates a presenter that reports cancel results on the dashboard view model. */
  public CancelQuestPresenter(DashboardViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CancelQuestOutputData outputData) {
    DashboardState state = viewModel.getState();
    state.setMessage("Quest cancelled. No EXP this time.");
    state.setErrorMessage(null);
    viewModel.firePropertyChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    DashboardState state = viewModel.getState();
    state.setMessage(null);
    state.setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }
}
