package interface_adapter.create_prediction;

import java.util.ArrayList;
import java.util.List;

public class CreatePredictionViewModel {

    private final List<CreatePredictionViewModelListener> listeners = new ArrayList<>();

    private CreateState state = new CreateState();

    public static final String VIEW_NAME = "create prediction";

    public CreateState getState() { return this.state; }

    public void setState(CreateState state){ this.state = state; }

    public void addListener(CreatePredictionViewModelListener listener) { listeners.add(listener); }

    public void notifyStateChanged() {
        for (CreatePredictionViewModelListener listener : listeners){
            listener.stateChanged();
        }
    }


}
