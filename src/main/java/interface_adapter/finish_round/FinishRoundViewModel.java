package interface_adapter.finish_round;

import java.util.ArrayList;
import java.util.List;

/**
 * View Model for the Finish Round View
 */
public class FinishRoundViewModel {
    public static final String VIEW_NAME = "Finish Round";
    private final List<FinishRoundViewModelListener> listeners = new ArrayList<>();
    private FinishRoundState state = new FinishRoundState();

    public FinishRoundState getState() {return state;}
    public void setState(FinishRoundState value) {state = value;}

    public void addListener(FinishRoundViewModelListener listener) {listeners.add(listener);}

    public void notifyStateChanged() {
        for (FinishRoundViewModelListener listener : new ArrayList<>(listeners)){
            listener.stateChanged();
        }
    }
}
