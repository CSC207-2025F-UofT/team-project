package interface_adapter.bucket_list;

import use_case.DishData;
import use_case.bucket_list.BucketListInputBoundary;
import use_case.bucket_list.BucketListInputData;

import java.util.List;

public class BucketListController {
    private final BucketListInputBoundary bucketList;

    public BucketListController(BucketListInputBoundary bucketList) {
        this.bucketList = bucketList;
    }

    public void setSaved(String userId, DishData dish, boolean saved) {
        bucketList.setSaved(new BucketListInputData(userId, dish, saved));
    }

    public void loadSavedStatuses(String userId, List<DishData> dishes) {
        bucketList.loadSavedStatuses(userId, dishes);
    }

    public void loadItems(String userId) {
        bucketList.loadItems(userId);
    }
}
