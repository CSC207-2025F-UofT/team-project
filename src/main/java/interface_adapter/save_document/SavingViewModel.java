package interface_adapter.save_document;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the saving a document View.
 */
public class SavingViewModel {

    public static final String TITLE_LABEL = "Save Document View";

    private final List<SavingViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "save document";

    private SaveDocumentState state = new SaveDocumentState();

    public SaveDocumentState getState() {
        return this.state;
    }

    public void setState(SaveDocumentState state) {
        this.state = state;
    }

    public void addListener(SavingViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (SavingViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}