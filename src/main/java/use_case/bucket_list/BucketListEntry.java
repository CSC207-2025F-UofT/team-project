package use_case.bucket_list;

import use_case.DishData;
import java.time.LocalDate;

/** A saved card and the date it was added to this passport. */
public final class BucketListEntry {
    public final DishData dish;
    public final LocalDate addedOn;

    public BucketListEntry(DishData dish, LocalDate addedOn) {
        this.dish = dish;
        this.addedOn = addedOn;
    }
}
