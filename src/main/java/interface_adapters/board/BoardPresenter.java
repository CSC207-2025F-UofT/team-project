package interface_adapters.board;

import interface_adapters.IFENToArrayConverter;
import usecases.navigate_game.NavigateGameOutputBoundary;
import usecases.navigate_game.NavigateGameOutputData;

import java.util.Arrays;
import java.util.Collections;

public class BoardPresenter implements NavigateGameOutputBoundary{
    private final BoardViewModel viewModel;
    private final IFENToArrayConverter fenConverter;

    /**
     * Creates a presenter for the board view model.
     *
     * @param viewModel model that holds the board shown by the view
     * @param fenConverter converter for the selected FEN position
     */
    public BoardPresenter(BoardViewModel viewModel, IFENToArrayConverter fenConverter){
        this.viewModel = viewModel;
        this.fenConverter = fenConverter;
    }

    /**
     * Publishes a successful result as an oriented display grid and notifies listeners.
     * The grid is rotated by 180 degrees when the selected user plays Black.
     * A failed result leaves the display state unchanged and sends no notification.
     *
     * @param outputData result supplied by the navigation use case
     */
    @Override
    public void setBoardState(NavigateGameOutputData outputData) {
        if(outputData.isSuccess()) {
            char[][] boardState = fenConverter.FENToArray(outputData.getFenBoardState());
            if (outputData.isUserBlack()){
                Collections.reverse(Arrays.asList(boardState));
                for (char[] row : boardState){
                    for (int i = 0; i < row.length / 2; i++) {
                        char temp = row[i];
                        row[i] = row[row.length - 1 - i];
                        row[row.length - 1 - i] = temp;
                    }
                }
            }
            this.viewModel.getState().setBoardState(boardState);
            this.viewModel.notifyStateChanged();
        }
    }
}
