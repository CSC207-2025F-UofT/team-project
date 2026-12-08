package InterfaceAdapter.FillQuestionnaire;

import java.util.ArrayList;
import java.util.List;

import InterfaceAdapter.ViewModelListener;
import InterfaceAdapter.ViewModel;
import InterfaceAdapter.State;

public class FillQuestionnaireViewModel implements ViewModel{
    public static final String VIEW_NAME = "questionnaire";
    private final List<ViewModelListener> listeners = new ArrayList<>();

    private State state = new FillQuestionnaireState();

    @Override
    public State getState() {
        return this.state;
    }

    @Override 
    public void setState(State state) {
        this.state = state;
    }

    @Override
    public void addListener(ViewModelListener listener) {
        listeners.add(listener);
    }

    @Override
    public void notifyStateChanged() {
        for (ViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
