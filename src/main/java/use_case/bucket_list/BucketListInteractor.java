package use_case.bucket_list;

import entities.BucketListItem;
import entities.Dish;
import entities.Passport;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import use_case.DishData;

/** Loads saved dishes and persists membership changes in the owning user's passport. */
public class BucketListInteractor implements BucketListInputBoundary {
    private final BucketListDataAccessInterface passports;
    private final BucketListOutputBoundary presenter;

    /**
     * Connects bucket-list operations to passport storage and presentation.
     *
     * @param passports storage for user passports
     * @param presenter recipient of the use case's outcome
     */
    public BucketListInteractor(
            BucketListDataAccessInterface passports, BucketListOutputBoundary presenter) {
        this.presenter = presenter;
        this.passports = passports;
    }

    /**
     * Requests the specified bucket-list membership for a dish.
     *
     * @param input owner, dish and desired saved status
     */
    @Override
    public void setSaved(BucketListInputData input) {
        Passport original = passports.getPassport(input.userId);
        BucketListItem existing = findItem(original, input.dish);
        if (input.saved == (existing != null)) {
            return;
        }

        // The DAO caches passports. Publish the change only after the write succeeds.
        Passport updated = new Passport(original);
        if (input.saved) {
            updated.addToBucketList(
                    new BucketListItem(
                            UUID.randomUUID().toString(), input.dish.toDish(), LocalDate.now()));
        } else {
            updated.removeFromBucketList(existing.getId());
        }
        passports.savePassport(updated);
    }

    /**
     * Requests one membership flag per dish, preserving the supplied order.
     *
     * @param userId stable ID of the passport owner
     * @param dishes dishes in the order their membership flags are needed
     */
    @Override
    public void loadSavedStatuses(String userId, List<DishData> dishes) {
        Passport passport = passports.getPassport(userId);
        List<Boolean> saved = new ArrayList<>();
        for (DishData dish : dishes) {
            saved.add(findItem(passport, dish) != null);
        }
        presenter.presentSavedStatuses(saved);
    }

    /**
     * Requests the saved dishes and their save dates for the user.
     *
     * @param userId stable ID of the passport owner
     */
    @Override
    public void loadItems(String userId) {
        List<BucketListEntry> entries = new ArrayList<>();
        for (BucketListItem item : passports.getPassport(userId).getBucketList()) {
            entries.add(new BucketListEntry(new DishData(item.getDish()), item.getAddedOn()));
        }
        presenter.presentItems(entries);
    }

    /**
     * Matches by recipe ID when both IDs exist, otherwise by country and dish name ignoring case.
     *
     * @param passport passport whose stamps and saved dishes are used
     * @param dish recipe associated with this operation
     * @return the matching saved item, or null if absent
     */
    private static BucketListItem findItem(Passport passport, DishData dish) {
        for (BucketListItem item : passport.getBucketList()) {
            Dish stored = item.getDish();
            if (stored.getId() != null
                    && !stored.getId().isBlank()
                    && dish.id != null
                    && !dish.id.isBlank()) {
                if (stored.getId().equals(dish.id)) {
                    return item;
                }
            } else if (stored.getCountryCode().equalsIgnoreCase(dish.countryCode)
                    && stored.getName().equalsIgnoreCase(dish.name)) {
                // Older passport entries can lack a dish ID.
                return item;
            }
        }
        return null;
    }
}
