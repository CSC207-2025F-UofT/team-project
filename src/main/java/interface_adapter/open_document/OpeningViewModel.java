package interface_adapter.open_document;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the opening a document View.
 */
public class OpeningViewModel {

    public static final String TITLE_LABEL = "Opening Document View";

    private final List<OpeningViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "opening document";

    private OpenDocumentState state = new OpenDocumentState();

    private List<String> accessibleDocumentNames = new ArrayList<>();

    public OpenDocumentState getState() {
        return this.state;
    }

    public void setState(OpenDocumentState state) {
        this.state = state;
    }

    public void addListener(OpeningViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (OpeningViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }

    public void setCurrentDocument(String name, String contents) {
        state.setName(name);
        state.setContents(contents);
        state.setError(null);
        notifyStateChanged();
    }

    public List<String> getAccessibleDocumentNames() {
        return new ArrayList<>(accessibleDocumentNames);
    }

    public void setAccessibleDocumentNames(List<String> names) {
        this.accessibleDocumentNames = new ArrayList<>(names);

        for (OpeningViewModelListener listener : listeners) {
            listener.accessibleDocumentsChanged();
        }
    }

    public void addAccessibleDocumentName(String documentName) {
        if (!accessibleDocumentNames.contains(documentName)) {
            accessibleDocumentNames.add(documentName);
            for (OpeningViewModelListener listener : listeners) {
                listener.accessibleDocumentsChanged();
            }
        }
    }
}