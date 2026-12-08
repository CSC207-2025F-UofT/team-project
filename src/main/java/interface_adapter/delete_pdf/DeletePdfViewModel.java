package interface_adapter.delete_pdf;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the DeletePdf View.
 */
public class DeletePdfViewModel {
    public static final String VIEW_NAME = "delete pdf";
    private final List<DeletePdfViewModelListener> listeners = new ArrayList<>();
    private DeletePdfState state = new DeletePdfState();

    public DeletePdfState getState() {
        return state;
    }

    public void setState(DeletePdfState state) {
        this.state = state;
    }

    public void addListener(DeletePdfViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (DeletePdfViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}