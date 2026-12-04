package interface_adapter.bucket_list;

import interface_adapter.discover_dishes.DishCardData;

import java.time.LocalDate;

public final class SavedDish {
    public final DishCardData dish;
    public final LocalDate addedOn;

    public SavedDish(DishCardData dish, LocalDate addedOn) {
        this.dish = dish;
        this.addedOn = addedOn;
    }
}
