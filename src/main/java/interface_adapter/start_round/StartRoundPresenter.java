package interface_adapter.start_round;

import interface_adapter.ViewManagerModel;
import interface_adapter.game.GameState;
import interface_adapter.game.GameViewModel;
import use_case.start_round.StartRoundOutputBoundary;
import use_case.start_round.StartRoundOutputData;

/**
 * Presenter for the start round use case
 */
public class StartRoundPresenter implements StartRoundOutputBoundary {
    private final GameViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public StartRoundPresenter(GameViewModel viewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(StartRoundOutputData data) {
        GameState state = new GameState();
        state.addImageURL(data.getImageURL());

        state.setAttemptsLeft(data.getAttemptsLeft());
        state.setMessage("Guess the city!");

        viewModel.setState(state);
        viewModel.firePropertyChanged();

        viewManagerModel.setState(GameViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

}
