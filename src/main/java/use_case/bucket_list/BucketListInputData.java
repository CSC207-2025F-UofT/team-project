package use_case.bucket_list;

import use_case.DishData;

public final class BucketListInputData {
    public final String userId;
    public final DishData dish;
    public final boolean saved;

    public BucketListInputData(String userId, DishData dish, boolean saved) {
        this.userId = userId;
        this.dish = dish;
        this.saved = saved;
    }
}
