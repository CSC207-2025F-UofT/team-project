package interface_adapter.upload_pdf;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the UploadPdf View.
 */
public class UploadPdfViewModel {
    public static final String VIEW_NAME = "upload pdf";
    private final List<UploadPdfViewModelListener> listeners = new ArrayList<>();
    private UploadPdfState state = new UploadPdfState();

    public UploadPdfState getState() {
        return state;
    }

    public void setState(UploadPdfState state) {
        this.state = state;
    }

    public void addListener(UploadPdfViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (UploadPdfViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}