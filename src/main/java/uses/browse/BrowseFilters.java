package uses.browse;

import lombok.Getter;

/**
 * The user's browse filters. A blank text field or null price means that filter is not applied.
 */
@Getter
public final class BrowseFilters {
    private final String category;
    private final String gender;
    private final Double minPrice;
    private final Double maxPrice;

    public BrowseFilters(String category, String gender, Double minPrice, Double maxPrice) {
        this.category = category == null ? "" : category.trim();
        this.gender = gender == null ? "" : gender.trim();
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public static BrowseFilters none() {
        return new BrowseFilters("", "", null, null);
    }
}
