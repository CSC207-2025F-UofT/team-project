package interface_adapter.bucket_list;

import java.util.List;

/** Holds the latest saved cards and membership flags supplied by the presenter. */
public class BucketListViewModel {
    private List<Boolean> savedStatuses = List.of();
    private List<SavedDish> items = List.of();

    /**
     * Supplies star states for the most recent membership lookup.
     *
     * @return saved flags in the order dishes were requested
     */
    public List<Boolean> getSavedStatuses() {
        return savedStatuses;
    }

    /**
     * Stores a snapshot of membership flags for the displayed cards.
     *
     * @param saved membership flags in request order
     */
    void setSavedStatuses(List<Boolean> saved) {
        savedStatuses = List.copyOf(saved);
    }

    /**
     * Supplies cards for the bucket-list dialog.
     *
     * @return the most recently loaded saved dishes
     */
    public List<SavedDish> getItems() {
        return items;
    }

    /**
     * Stores a snapshot of the saved dishes for display.
     *
     * @param items saved recipes with their original save dates
     */
    void setItems(List<SavedDish> items) {
        this.items = List.copyOf(items);
    }
}
