package interface_adapters.game_eval;

import java.util.ArrayList;

public class GameEvalViewModel {
    private final ArrayList<GameEvalViewModelListener> listeners = new ArrayList<>();
    private final GameEvalState state;

    public GameEvalViewModel() {
        this.state = new GameEvalState(0);
    }

    public void addListener(GameEvalViewModelListener listener) {
        listeners.add(listener);
    }

    public GameEvalState getState() {
        return this.state;
    }

    public void notifyStateChanged() {
        for (GameEvalViewModelListener listener : listeners) {
            listener.evalChanged();
        }
    }
}
