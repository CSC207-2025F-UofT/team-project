package interface_adapter;

import javax.swing.SwingUtilities;
import use_case.GameOutputBoundary;
import use_case.GameOutputData;

/** Updates the view model on the Swing event dispatch thread. */
public class GamePresenter implements GameOutputBoundary {

    private final GameViewModel model;

    public GamePresenter(GameViewModel model) {
        this.model = model;
    }

    @Override
    public void present(GameOutputData data) {
        SwingUtilities.invokeLater(() -> {
            // Read the current busy value when this update executes.
            boolean busy = model.getState().busy();

            model.setState(new GameViewState(data, busy));
        });
    }
}