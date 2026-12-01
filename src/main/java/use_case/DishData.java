package use_case;

import entities.Dish;

/** A dish as it crosses the discovery and bucket-list boundaries. */
public final class DishData {
    public final String id;
    public final String name;
    public final String countryCode;
    public final String category;
    public final String imageUrl;
    public final String instruction;
    public final boolean manual;

    public DishData(Dish dish) {
        id = dish.getId();
        name = dish.getName();
        countryCode = dish.getCountryCode();
        category = dish.getCategory();
        imageUrl = dish.getThumbnailUrl();
        instruction = dish.getInstruction();
        manual = dish.isManual();
    }

    public Dish toDish() {
        return new Dish(id, name, countryCode, category, imageUrl, instruction, manual);
    }
}
