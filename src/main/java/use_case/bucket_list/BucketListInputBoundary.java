package use_case.bucket_list;

import use_case.DishData;
import java.util.List;

public interface BucketListInputBoundary {
    void setSaved(BucketListInputData input);

    boolean isSaved(String userId, DishData dish);

    List<BucketListEntry> getItems(String userId);
}
