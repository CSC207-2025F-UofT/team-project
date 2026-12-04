package use_case.bucket_list;

import java.util.List;

public interface BucketListOutputBoundary {
    /** One flag for each requested dish, in request order. */
    void presentSavedStatuses(List<Boolean> saved);

    void presentItems(List<BucketListEntry> items);
}
