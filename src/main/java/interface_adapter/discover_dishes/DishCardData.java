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

    public DishCardData(String id, String name, String countryCode, String category, String imageUrl,
                        String instruction, boolean manual) {
        this.id = id;
        this.name = name;
        this.countryCode = countryCode;
        this.category = category;
        this.imageUrl = imageUrl;
        this.instruction = instruction;
        this.manual = manual;
    }
}
