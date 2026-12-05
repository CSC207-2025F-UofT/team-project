package interface_adapter.bucket_list;

import interface_adapter.discover_dishes.DishCardData;
import interface_adapter.discover_dishes.DishCardMapper;
import use_case.bucket_list.BucketListInputBoundary;
import use_case.bucket_list.BucketListInputData;

import java.util.List;
import java.util.stream.Collectors;

public class BucketListController {
    private final BucketListInputBoundary bucketList;

    public BucketListController(BucketListInputBoundary bucketList) {
        this.bucketList = bucketList;
    }

    public void setSaved(String userId, DishCardData dish, boolean saved) {
        bucketList.setSaved(new BucketListInputData(userId, DishCardMapper.toInput(dish), saved));
    }

    public void loadSavedStatuses(String userId, List<DishCardData> dishes) {
        bucketList.loadSavedStatuses(userId, dishes.stream().map(DishCardMapper::toInput).collect(Collectors.toList()));
    }

    public void loadItems(String userId) {
        bucketList.loadItems(userId);
    }
}
