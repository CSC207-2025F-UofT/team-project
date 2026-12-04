package interface_adapter.bucket_list;

import java.util.List;

public class BucketListViewModel {
    private List<Boolean> savedStatuses = List.of();
    private List<SavedDish> items = List.of();

    public List<Boolean> getSavedStatuses() {
        return savedStatuses;
    }

    void setSavedStatuses(List<Boolean> saved) {
        savedStatuses = List.copyOf(saved);
    }

    public List<SavedDish> getItems() {
        return items;
    }

    void setItems(List<SavedDish> items) {
        this.items = List.copyOf(items);
    }
}
