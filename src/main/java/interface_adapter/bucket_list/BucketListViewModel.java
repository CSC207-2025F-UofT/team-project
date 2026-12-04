package interface_adapter.bucket_list;

import use_case.bucket_list.BucketListEntry;

import java.util.List;

public class BucketListViewModel {
    private List<Boolean> savedStatuses = List.of();
    private List<BucketListEntry> items = List.of();

    public List<Boolean> getSavedStatuses() {
        return savedStatuses;
    }

    void setSavedStatuses(List<Boolean> saved) {
        savedStatuses = List.copyOf(saved);
    }

    public List<BucketListEntry> getItems() {
        return items;
    }

    void setItems(List<BucketListEntry> items) {
        this.items = List.copyOf(items);
    }
}
