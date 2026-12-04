package interface_adapter.bucket_list;

import interface_adapter.discover_dishes.DishCardMapper;
import use_case.bucket_list.BucketListEntry;
import use_case.bucket_list.BucketListOutputBoundary;

import java.util.List;
import java.util.stream.Collectors;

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
        model.setItems(items.stream()
                .map(item -> new SavedDish(DishCardMapper.toCard(item.dish), item.addedOn))
                .collect(Collectors.toList()));
    }
}
