package use_case.bucket_list;

import use_case.DishData;
import java.util.List;

public interface BucketListInputBoundary {
    void setSaved(BucketListInputData input);

    void loadSavedStatuses(String userId, List<DishData> dishes);

    void loadItems(String userId);
}
