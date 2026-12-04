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
        this(dish.getId(), dish.getName(), dish.getCountryCode(), dish.getCategory(),
                dish.getThumbnailUrl(), dish.getInstruction(), dish.isManual());
    }

    public DishData(String id, String name, String countryCode, String category, String imageUrl,
                    String instruction, boolean manual) {
        this.id = id;
        this.name = name;
        this.countryCode = countryCode;
        this.category = category;
        this.imageUrl = imageUrl;
        this.instruction = instruction;
        this.manual = manual;
    }

    public Dish toDish() {
        return new Dish(id, name, countryCode, category, imageUrl, instruction, manual);
    }
}
