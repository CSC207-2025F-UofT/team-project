package interface_adapter.add_item;

import java.util.ArrayList;
import java.util.List;

public class AddItemViewModel {
    private final List<AddItemViewModelListener> listeners = new ArrayList<>();

    public void addListener(AddItemViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyItemSaved() {
        for (AddItemViewModelListener listener : listeners) {
            listener.itemSaved();
        }
    }

    public void notifySaveFailed(String errorMessage) {
        for (AddItemViewModelListener listener : listeners) {
            listener.saveFailed(errorMessage);
        }
    }
}
