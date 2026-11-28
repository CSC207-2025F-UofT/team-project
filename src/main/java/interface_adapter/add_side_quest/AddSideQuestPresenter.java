package interface_adapter.add_side_quest;

import use_case.add_side_quest.AddSideQuestOutputBoundary;
import use_case.add_side_quest.AddSideQuestOutputData;

/**
 * Turns what the interactor reports into messages for the Add Side Quest screen.
 */
public class AddSideQuestPresenter implements AddSideQuestOutputBoundary {
    private final AddSideQuestViewModel viewModel;

    /**
     * Makes the presenter.
     *
     * @param viewModel the view model it updates
     */
    public AddSideQuestPresenter(AddSideQuestViewModel viewModel) {
        this.viewModel = viewModel;
    }

    /**
     * Shows a message saying the quest got added and how much XP it's worth.
     *
     * @param outputData info about the saved quest
     */
    @Override
    public void prepareSuccessView(AddSideQuestOutputData outputData) {
        AddSideQuestState state = viewModel.getState();
        state.setErrorMessage(null);
        state.setSavedQuestId(outputData.getQuestId());
        state.setSuccessMessage("Added \"" + outputData.getQuestName() + "\"! It's worth "
                + outputData.getExp() + " XP.");
        viewModel.firePropertyChanged();
    }

    /**
     * Shows the error, and clears any old success message so they don't both show up.
     *
     * @param error what went wrong
     */
    @Override
    public void prepareFailView(String error) {
        AddSideQuestState state = viewModel.getState();
        state.setSuccessMessage(null);
        state.setSavedQuestId(null);
        state.setErrorMessage(error);
        viewModel.firePropertyChanged();
    }
}
