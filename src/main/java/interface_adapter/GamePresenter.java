package interface_adapter;

import use_case.GameOutputBoundary;
import use_case.GameOutputData;

/** Updates the view model through an injected UI dispatcher. */
public class GamePresenter implements GameOutputBoundary {

    private final GameViewModel model;
    private final UiDispatcher uiDispatcher;

    public GamePresenter(GameViewModel model, UiDispatcher uiDispatcher) {
        this.model = model;
        this.uiDispatcher = uiDispatcher;
    }

    @Override
    public void present(GameOutputData data) {
        uiDispatcher.dispatch(() -> {
            // Read the current busy value when this update executes.
            boolean busy = model.getState().busy();

            model.setState(new GameViewState(data, busy));
        });
    }
}
