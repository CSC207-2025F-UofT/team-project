package interface_adapter.bucket_list;

import use_case.bucket_list.BucketListEntry;
import use_case.bucket_list.BucketListOutputBoundary;

import java.util.List;

public class BucketListPresenter implements BucketListOutputBoundary {
    private final BucketListViewModel model;

    public BucketListPresenter(BucketListViewModel model) {
        this.model = model;
    }

    @Override
    public void presentSavedStatuses(List<Boolean> saved) {
        model.setSavedStatuses(saved);
    }

    @Override
    public void presentItems(List<BucketListEntry> items) {
        model.setItems(items);
    }
}
