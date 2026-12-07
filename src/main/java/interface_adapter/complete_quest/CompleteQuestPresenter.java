package interface_adapter.complete_quest;

import interface_adapter.dashboard.DashboardState;
import interface_adapter.dashboard.DashboardViewModel;
import use_case.complete_quest.CompleteQuestOutputBoundary;
import use_case.complete_quest.CompleteQuestOutputData;

/** Shows the EXP earned (and any level-up), or why the quest can't be completed yet. */
public class CompleteQuestPresenter implements CompleteQuestOutputBoundary {

  private final DashboardViewModel viewModel;

  /** Creates a presenter that reports completion results on the dashboard view model. */
  public CompleteQuestPresenter(DashboardViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(CompleteQuestOutputData outputData) {
    String message = "Quest complete! +" + outputData.getExpGained() + " EXP";
    if (outputData.isLeveledUp()) {
      message += " · Level up! You're now level " + outputData.getNewLevel();
    }
    DashboardState state = viewModel.getState();
    state.setMessage(message);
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

  @Override
  public void promptJournal(String questId) {
    viewModel.getState().setJournalPromptQuestId(questId);
    viewModel.firePropertyChanged();
  }
}
