package interface_adapter.import_image;

import java.util.ArrayList;
import java.util.List;

public class ImportImageViewModel {

    public static final String VIEW_NAME = "canvas";

    private final List<ImportImageViewModelListener> listeners = new ArrayList<>();

    private ImportImageState state = new ImportImageState();

    public ImportImageState getState() {
        return this.state;
    }

    public void setState(ImportImageState state) {
        this.state = state;
    }

    public void addListener(ImportImageViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (ImportImageViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
