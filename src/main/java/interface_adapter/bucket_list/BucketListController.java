package interface_adapter.bucket_list;

import interface_adapter.discover_dishes.DishCardData;
import interface_adapter.discover_dishes.DishCardMapper;
import java.util.List;
import java.util.stream.Collectors;
import use_case.bucket_list.BucketListInputBoundary;
import use_case.bucket_list.BucketListInputData;

/** Translates card selections into requests for the active user's bucket list. */
public class BucketListController {
    private final BucketListInputBoundary bucketList;

    /**
     * Connects saved-dish actions to the bucket-list use case.
     *
     * @param bucketList entry point for saved-dish operations
     */
    public BucketListController(BucketListInputBoundary bucketList) {
        this.bucketList = bucketList;
    }

    /**
     * Requests the specified bucket-list membership for a dish.
     *
     * @param userId stable ID of the passport owner
     * @param dish recipe associated with this operation
     * @param saved whether the dish should be saved
     */
    public void setSaved(String userId, DishCardData dish, boolean saved) {
        bucketList.setSaved(new BucketListInputData(userId, DishCardMapper.toInput(dish), saved));
    }

    /**
     * Requests one membership flag per dish, preserving the supplied order.
     *
     * @param userId stable ID of the passport owner
     * @param dishes dishes in the order their membership flags are needed
     */
    public void loadSavedStatuses(String userId, List<DishCardData> dishes) {
        bucketList.loadSavedStatuses(
                userId, dishes.stream().map(DishCardMapper::toInput).collect(Collectors.toList()));
    }

    /**
     * Requests the saved dishes and their save dates for the user.
     *
     * @param userId stable ID of the passport owner
     */
    public void loadItems(String userId) {
        bucketList.loadItems(userId);
    }
}
