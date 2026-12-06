package interface_adapter.search_paper;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Observable ViewModel for the Search Paper screen using PropertyChangeSupport.
 */
public class SearchPaperViewModel {
    public static final String VIEW_NAME = "search paper";
    public static final String STATE_PROPERTY = "state";

    public static final String TITLE_LABEL = "Bioinformatics Paper Search";
    public static final String QUERY_LABEL = "Query / Gene:";
    public static final String MAX_COUNT_LABEL = "Max Results:";
    public static final String GENE_FILTER_LABEL = "Filter by Gene:";
    public static final String SEARCH_BUTTON_LABEL = "Search";
    public static final String OPEN_LINK_BUTTON_LABEL = "Open Paper Link";
    public static final String SAVE_PAPER_BUTTON_LABEL = "Save Paper";

    private SearchPaperState state = new SearchPaperState();
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);

    public SearchPaperState getState() {
        return state;
    }

    public void setState(SearchPaperState state) {
        this.state = state == null ? new SearchPaperState() : state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(STATE_PROPERTY, null, this.state);
    }

    public void firePropertyChanged(String propertyName) {
        support.firePropertyChange(propertyName, null, this.state);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
}
