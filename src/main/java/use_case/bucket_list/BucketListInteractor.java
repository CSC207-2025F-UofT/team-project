package use_case.bucket_list;

import entities.BucketListItem;
import entities.Dish;
import entities.Passport;
import use_case.DishData;
import use_case.stamp_dish.StampDishDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BucketListInteractor implements BucketListInputBoundary {
    private final StampDishDataAccessInterface passports;

    private final BucketListOutputBoundary presenter;

    public BucketListInteractor(StampDishDataAccessInterface passports, BucketListOutputBoundary presenter) {
        this.presenter = presenter;
        this.passports = passports;
    }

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
            updated.addToBucketList(new BucketListItem(UUID.randomUUID().toString(),
                    input.dish.toDish(), LocalDate.now()));
        } else {
            updated.removeFromBucketList(existing.getId());
        }
        passports.savePassport(updated);
    }

    @Override
    public void loadSavedStatuses(String userId, List<DishData> dishes) {
        Passport passport = passports.getPassport(userId);
        List<Boolean> saved = new ArrayList<>();
        for (DishData dish : dishes) {
            saved.add(findItem(passport, dish) != null);
        }
        presenter.presentSavedStatuses(saved);
    }

    @Override
    public void loadItems(String userId) {
        List<BucketListEntry> entries = new ArrayList<>();
        for (BucketListItem item : passports.getPassport(userId).getBucketList()) {
            entries.add(new BucketListEntry(new DishData(item.getDish()), item.getAddedOn()));
        }
        presenter.presentItems(entries);
    }

    private static BucketListItem findItem(Passport passport, DishData dish) {
        for (BucketListItem item : passport.getBucketList()) {
            Dish stored = item.getDish();
            if (stored.getId() != null && !stored.getId().isBlank()
                    && dish.id != null && !dish.id.isBlank()) {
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
