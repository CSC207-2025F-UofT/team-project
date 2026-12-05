package entities;

/** A dish, with the country it comes from. */
public class Dish {
    private final String id;
    private final String name;
    private final String countryCode;
    private final String category;
    private final String thumbnailUrl;
    private final String instruction;
    private final boolean isManual;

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
     * @throws NullPointerException if the name or country code is null
     */
    public Dish(
            String id,
            String name,
            String countryCode,
            String category,
            String thumbnailUrl,
            String instruction,
            boolean isManual) {
        if (name == null) {
            throw new NullPointerException("The input dish's name cannot be empty.");
        }
        if (countryCode == null) {
            throw new NullPointerException("The input dish's country code cannot be empty.");
        }

        this.id = id;
        this.name = name;
        this.countryCode = countryCode;
        this.category = category;
        this.thumbnailUrl = thumbnailUrl;
        this.isManual = isManual;
        this.instruction = instruction;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public String getCategory() {
        return category;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public String getInstruction() {
        return instruction;
    }

    public boolean isManual() {
        return isManual;
    }
}
