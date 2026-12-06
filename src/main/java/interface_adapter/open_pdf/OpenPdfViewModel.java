package interface_adapter.open_pdf;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the OpenPdf View.
 */
public class OpenPdfViewModel {
    public static final String VIEW_NAME = "open pdf";
    private final List<OpenPdfViewModelListener> listeners = new ArrayList<>();
    private OpenPdfState state = new OpenPdfState();

    public OpenPdfState getState() {
        return state;
    }

    public void setState(OpenPdfState state) {
        this.state = state;
    }

    public void addListener(OpenPdfViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (OpenPdfViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}