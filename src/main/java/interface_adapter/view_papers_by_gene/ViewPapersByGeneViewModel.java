package interface_adapter.view_papers_by_gene;

import java.util.ArrayList;
import java.util.List;

public class ViewPapersByGeneViewModel {
    private final ViewPapersByGeneState state = new ViewPapersByGeneState();
    private final List<ViewPapersByGeneViewModelListener> listeners = new ArrayList<>();

    public ViewPapersByGeneState getState() {
        return state;
    }

    public void addListener(ViewPapersByGeneViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        listeners.forEach(ViewPapersByGeneViewModelListener::stateChanged);
    }
}
