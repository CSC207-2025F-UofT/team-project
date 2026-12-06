package interface_adapters.player_cards;

import usecases.load_player_cards.LoadPlayerCardsOutputBoundary;
import usecases.load_player_cards.LoadPlayerCardsOutputData;

public class PlayerCardsPresenter implements LoadPlayerCardsOutputBoundary {
    private PlayerCardsViewModel viewModel;

    public PlayerCardsPresenter(PlayerCardsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void loadPlayerCards(LoadPlayerCardsOutputData outputData) {
        if (outputData.isSuccess()) {
            PlayerCardsState newState = new PlayerCardsState(
                    outputData.getUserPfp(),
                    outputData.getOpponentPfp(),
                    outputData.getUserName(),
                    outputData.getOpponentName(),
                    outputData.getUserElo(),
                    outputData.getOpponentElo(),
                    viewModel.getState().getSize(),
                    viewModel.getState().getBackground(),
                    viewModel.getState().getFont(),
                    viewModel.getState().getTextColor()
            );

            viewModel.setState(newState);
            viewModel.notifyStateChanged();
        }
    }
}
