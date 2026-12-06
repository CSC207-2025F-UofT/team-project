package interface_adapter.create_document;

import java.util.ArrayList;
import java.util.List;

/**
 * The ViewModel for the creating a document View.
 */
public class CreationViewModel {

    public static final String TITLE_LABEL = "Create Document View";
    public static final String NAME_LABEL = "Choose document name";

    public static final String CREATION_BUTTON_LABEL = "Create document";
    public static final String CANCEL_BUTTON_LABEL = "Cancel";

    private final List<CreationViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "create new document";

    private NewDocumentState state = new NewDocumentState();

    public NewDocumentState getState() {
        return this.state;
    }

    public void setState(NewDocumentState state) {
        this.state = state;
    }

    public void addListener(CreationViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (CreationViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}