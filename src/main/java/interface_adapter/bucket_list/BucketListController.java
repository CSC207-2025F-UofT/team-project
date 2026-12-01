package interface_adapter.bucket_list;

import use_case.DishData;
import use_case.bucket_list.BucketListEntry;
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

    public boolean isSaved(String userId, DishData dish) {
        return bucketList.isSaved(userId, dish);
    }

    public List<BucketListEntry> getItems(String userId) {
        return bucketList.getItems(userId);
    }
}
