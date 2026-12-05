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

    /**
     * Captures the recipe fields exchanged between use cases and adapters.
     *
     * @param dish recipe associated with this operation
     */
    public DishData(Dish dish) {
        this(
                dish.getId(),
                dish.getName(),
                dish.getCountryCode(),
                dish.getCategory(),
                dish.getThumbnailUrl(),
                dish.getInstruction(),
                dish.isManual());
    }

    /**
     * Captures the recipe fields exchanged between use cases and adapters.
     *
     * @param id recipe identifier
     * @param name recipe name
     * @param countryCode ISO alpha-3 country code
     * @param category recipe category when available
     * @param imageUrl recipe photo URL when available
     * @param instruction recipe preparation steps when available
     * @param manual whether the user entered the recipe manually
     */
    public DishData(
            String id,
            String name,
            String countryCode,
            String category,
            String imageUrl,
            String instruction,
            boolean manual) {
        this.id = id;
        this.name = name;
        this.countryCode = countryCode;
        this.category = category;
        this.imageUrl = imageUrl;
        this.instruction = instruction;
        this.manual = manual;
    }

    /**
     * Reconstructs the domain recipe for storage in a passport.
     *
     * @return the dish represented by these fields
     */
    public Dish toDish() {
        return new Dish(id, name, countryCode, category, imageUrl, instruction, manual);
    }
}
