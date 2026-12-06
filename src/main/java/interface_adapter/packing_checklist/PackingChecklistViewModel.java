package interface_adapter.packing_checklist;

import entity.PackingItem;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

public class PackingChecklistViewModel {

    private List<PackingItem> items = new ArrayList<>();
    private String error = "";
    private String successMessage = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public List<PackingItem> getItems() {
        List<PackingItem> result = new ArrayList<>();

        for (PackingItem item : items) {
            result.add(new PackingItem(
                    item.getItemId(),
                    item.getTripId(),
                    item.getName(),
                    item.getQuantity(),
                    item.isPacked()
            ));
        }

        return result;
    }

    public void setItems(List<PackingItem> items) {
        List<PackingItem> copy = new ArrayList<>();

        for (PackingItem item : items) {
            copy.add(new PackingItem(
                    item.getItemId(),
                    item.getTripId(),
                    item.getName(),
                    item.getQuantity(),
                    item.isPacked()
            ));
        }

        this.items = copy;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("packingItems", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
