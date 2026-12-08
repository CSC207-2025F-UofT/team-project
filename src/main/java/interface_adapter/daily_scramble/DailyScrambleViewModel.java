package interface_adapter.daily_scramble;


import java.util.ArrayList;
import java.util.List;

public class DailyScrambleViewModel {
    public static final String VIEW_NAME = "daily scramble";
    private DailyScrambleState state = new DailyScrambleState();
    private final List<DailyScrambleViewModelListener> listeners = new ArrayList<>();

    public DailyScrambleState getState() {
        return state;
    }

    public void setState(DailyScrambleState state) {
        this.state = state;
    }

    public void addListener(DailyScrambleViewModelListener listener) {
        listeners.add(listener);
    }

    /** Update every listener of state change. Call after updating the state. */
    public void firePropertyChanged() {
        for (DailyScrambleViewModelListener listener : listeners) {
            listener.onStateChanged(state);
        }
    }

}
