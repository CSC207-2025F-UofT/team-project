package interface_adapter.researcher_graph_stats;



import java.util.ArrayList;
import java.util.List;

public class ResearcherGraphViewModel {
    private final List<ResearcherGraphViewModelListener> listeners = new ArrayList<>();

    public static final String MEMORY_NAME = "memoryGraph";
    public static final String ATTENTION_NAME = "attentionGraph";
    public static final String MOOD_NAME = "moodGraph";

    private ResearcherGraphState state = new ResearcherGraphState();

    public ResearcherGraphState getState() {
        return this.state;
    }

    public void setState(ResearcherGraphState state) {
        this.state = state;
    }

    public void addListener(ResearcherGraphViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ResearcherGraphViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
