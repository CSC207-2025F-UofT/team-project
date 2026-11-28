package interface_adapter.edit_item;

import java.util.ArrayList;
import java.util.List;

public class EditItemViewModel {
    private final List<EditItemViewModelListener> listeners = new ArrayList<>();

    public void addListener(EditItemViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyItemSaved() {
        for (EditItemViewModelListener listener : listeners) {
            listener.itemSaved();
        }
    }

    public void notifySaveFailed(String errorMessage) {
        for (EditItemViewModelListener listener : listeners) {
            listener.saveFailed(errorMessage);
        }
    }
}
