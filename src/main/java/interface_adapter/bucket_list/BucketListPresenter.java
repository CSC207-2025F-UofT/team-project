package interface_adapter.bucket_list;

import interface_adapter.discover_dishes.DishCardMapper;
import java.util.List;
import java.util.stream.Collectors;
import use_case.bucket_list.BucketListEntry;
import use_case.bucket_list.BucketListOutputBoundary;

/** Converts saved dishes and membership flags into data the views can display. */
public class BucketListPresenter implements BucketListOutputBoundary {
    private final BucketListViewModel model;

    /**
     * Connects bucket-list results to the model used by cards and the saved list.
     *
     * @param model view model that receives the presented data
     */
    public BucketListPresenter(BucketListViewModel model) {
        this.model = model;
    }

    /**
     * Publishes a membership flag for each dish in the original request order.
     *
     * @param saved membership flags in request order
     */
    @Override
    public void presentSavedStatuses(List<Boolean> saved) {
        model.setSavedStatuses(saved);
    }

    /**
     * Publishes the saved dishes with their original save dates.
     *
     * @param items saved recipes with their original save dates
     */
    @Override
    public void presentItems(List<BucketListEntry> items) {
        model.setItems(
                items.stream()
                        .map(item -> new SavedDish(DishCardMapper.toCard(item.dish), item.addedOn))
                        .collect(Collectors.toList()));
    }
}
