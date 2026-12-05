package use_case.bucket_list;

import java.time.LocalDate;
import use_case.DishData;

/** A saved card and the date it was added to this passport. */
public final class BucketListEntry {
    public final DishData dish;
    public final LocalDate addedOn;

    /**
     * Pairs the saved recipe with the date it entered the passport.
     *
     * @param dish recipe associated with this operation
     * @param addedOn date the user saved the dish
     */
    public BucketListEntry(DishData dish, LocalDate addedOn) {
        this.dish = dish;
        this.addedOn = addedOn;
    }
}
