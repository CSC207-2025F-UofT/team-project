package entities;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Passport {
    private final String userId;
    private final List<DishStamp> stamps;
    private final List<BucketListItem> bucketList;

    public Passport(String userId) {
        this.userId = userId;
        this.stamps = new ArrayList<>();
        this.bucketList = new ArrayList<>();
    }

    /** A working copy for edits that must be persisted before becoming visible. */
    public Passport(Passport original) {
        this.userId = original.userId;
        this.stamps = new ArrayList<>(original.stamps);
        this.bucketList = new ArrayList<>(original.bucketList);
    }

    public String getUserId() {
        return userId;
    }

    public List<DishStamp> getStamps() {
        return stamps;
    }

    /**
     * Provides access to dishes saved in the passport.
     *
     * @return the passport's bucket-list entries
     */
    public List<BucketListItem> getBucketList() {
        return bucketList;
    }

    public void addStamp(DishStamp stamp) {
        stamps.add(stamp);
    }

    public boolean hasTried(String isoCode) {
        return !stampsFor(isoCode).isEmpty();
    }

    public List<DishStamp> stampsFor(String isoCode) {
        List<DishStamp> result = new ArrayList<>();
        for (DishStamp stamp : stamps) {
            if (stamp.getCountryCode().equals(isoCode)) {
                result.add(stamp);
            }
        }
        return result;
    }

    public Set<String> countriesTried() {
        Set<String> result = new HashSet<>();
        for (DishStamp stamp : stamps) {
            result.add(stamp.getCountryCode());
        }
        return result;
    }

    /**
     * Removes the stamp with the given id.
     *
     * @param stampId the id of the stamp to remove
     * @return true if a stamp was removed, false if no stamp has that id
     */
    public boolean removeStamp(String stampId) {
        return stamps.removeIf(stamp -> stamp.getId().equals(stampId));
    }

    public void addToBucketList(BucketListItem item) {
        bucketList.add(item);
    }

    /**
     * Removes entries matching the saved item's ID.
     *
     * @param itemId identifier of the bucket-list entry to remove
     */
    public void removeFromBucketList(String itemId) {
        bucketList.removeIf(item -> item.getId().equals(itemId));
    }
}
