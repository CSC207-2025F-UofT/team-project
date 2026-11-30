package interface_adapter.search_for_image;

import java.util.ArrayList;
import java.util.List;

public class SearchForImageViewModel {

    public static final String VIEW_NAME = "Image Search";

    private final List<SearchForImageViewModelListener> listeners = new ArrayList<>();

    private SearchForImageState state = new SearchForImageState();

    public SearchForImageState getState() {
        return this.state;
    }
    public void setState(SearchForImageState state) {
        this.state = state;
    }

    public void addListener(SearchForImageViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SearchForImageViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

}
