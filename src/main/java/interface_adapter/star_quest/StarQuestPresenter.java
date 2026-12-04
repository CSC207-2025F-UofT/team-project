package interface_adapter.star_quest;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.star_quest.StarQuestOutputBoundary;
import use_case.star_quest.StarQuestOutputData;

/**
 * Reports starring problems. A successful star needs no message: the heart
 * the user clicked already shows the new state.
 */
public class StarQuestPresenter implements StarQuestOutputBoundary {

  private final DashboardViewModel viewModel;

  /** Creates a presenter that reports starring results on the dashboard view model. */
  public StarQuestPresenter(DashboardViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(StarQuestOutputData outputData) {
    viewModel.getState().setErrorMessage(null);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    DashboardState state = viewModel.getState();
    state.setMessage(null);
    state.setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }
}
