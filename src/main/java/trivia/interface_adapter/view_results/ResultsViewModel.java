package trivia.interface_adapter.view_results;

import java.util.ArrayList;
import java.util.List;

public class ResultsViewModel {

    private ResultsState state = new ResultsState();

    private final List<ResultsViewModelListener> listeners = new ArrayList<>();

    public void addListener(ResultsViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged(){
        for (ResultsViewModelListener listener : listeners){
            listener.stateChanged();
        }
    }


    public ResultsState getState() {
        return state;
    }

    public void setState(ResultsState state) {
        this.state = state;
    }
}
