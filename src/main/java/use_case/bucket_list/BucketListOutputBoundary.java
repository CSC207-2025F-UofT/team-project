package use_case.bucket_list;

import java.util.List;

/** Delivers saved dishes and membership flags to the presentation layer. */
public interface BucketListOutputBoundary {
    /**
     * One flag for each requested dish, in request order.
     *
     * @param saved membership flags in request order
     */
    void presentSavedStatuses(List<Boolean> saved);

    /**
     * Publishes the saved dishes with their original save dates.
     *
     * @param items saved recipes with their original save dates
     */
    void presentItems(List<BucketListEntry> items);
}
