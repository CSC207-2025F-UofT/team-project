package interface_adapter.discover_dishes;

/** A dish displayed in search results or the signed-in user's bucket list. */
public final class DishCardData {
    public final String id;
    public final String name;
    public final String countryCode;
    public final String category;
    public final String imageUrl;
    public final String instruction;
    public final boolean manual;

    /**
     * Collects the recipe fields needed to display and save a card.
     *
     * @param id recipe identifier
     * @param name recipe name
     * @param countryCode ISO alpha-3 country code
     * @param category recipe category when available
     * @param imageUrl recipe photo URL when available
     * @param instruction recipe preparation steps when available
     * @param manual whether the user entered the recipe manually
     */
    public DishCardData(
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
}
