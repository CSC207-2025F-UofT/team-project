package interface_adapter.accept_quest;

import use_case.accept_quest.AcceptQuestOutputBoundary;
import use_case.accept_quest.AcceptQuestOutputData;

/** Turns the result of Accept Quest into the message shown on the page. */
public class AcceptQuestPresenter implements AcceptQuestOutputBoundary {
  private final AcceptQuestViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the view model to update
   */
  public AcceptQuestPresenter(AcceptQuestViewModel viewModel) {
    this.viewModel = viewModel;
  }

  @Override
  public void prepareSuccessView(AcceptQuestOutputData outputData) {
    viewModel.setResult("Quest started: " + outputData.getQuestName(), false);
  }

  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.setResult(errorMessage, true);
  }
}
