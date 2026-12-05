package use_case.bucket_list;

import java.util.List;
import use_case.DishData;

/** Defines operations for changing and reading one user's saved dishes. */
public interface BucketListInputBoundary {
    /**
     * Requests the specified bucket-list membership for a dish.
     *
     * @param input owner, dish and desired saved status
     */
    void setSaved(BucketListInputData input);

    /**
     * Requests one membership flag per dish, preserving the supplied order.
     *
     * @param userId stable ID of the passport owner
     * @param dishes dishes in the order their membership flags are needed
     */
    void loadSavedStatuses(String userId, List<DishData> dishes);

    /**
     * Requests the saved dishes and their save dates for the user.
     *
     * @param userId stable ID of the passport owner
     */
    void loadItems(String userId);
}
