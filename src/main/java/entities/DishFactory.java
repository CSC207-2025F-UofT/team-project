package entities;

/** Factory for creating Dish objects. */
public class DishFactory {
    /**
     * Creates a dish.
     *
     * @param id the dish's ID (TheMealDB ID, or generated for typed-in dishes)
     * @param name the dish's name
     * @param countryCode the ISO code of the dish's country
     * @param category the dish's category, e.g. "Seafood"
     * @param thumbnailUrl the dish's photo URL
     * @param instruction the recipe instructions
     * @param isManual whether the user typed the dish in
     * @return the new dish
     */
    public Dish create(
            String id,
            String name,
            String countryCode,
            String category,
            String thumbnailUrl,
            String instruction,
            Boolean isManual) {
        return new Dish(id, name, countryCode, category, thumbnailUrl, instruction, isManual);
    }
}
