package uses.browse;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The user's validated browse filters. Blank text, an empty color list or a null price means
 * that filter is not applied.
 */
@Getter
public final class BrowseFilters {
    /** Free text for semantic search, matched by meaning rather than exact words. */
    private final String searchText;
    /** Up to three colors as lowercase {@code #rrggbb} codes. */
    private final List<String> colors;
    private final String gender;
    private final Double minPrice;
    private final Double maxPrice;

    public BrowseFilters(String searchText, List<String> colors, String gender,
                         Double minPrice, Double maxPrice) {
        this.searchText = searchText == null ? "" : searchText.trim();
        this.colors = colors == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(colors));
        this.gender = gender == null ? "" : gender.trim();
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public static BrowseFilters none() {
        return new BrowseFilters("", Collections.emptyList(), "", null, null);
    }

    public boolean hasSearchText() {
        return !searchText.isEmpty();
    }

    public boolean hasColors() {
        return !colors.isEmpty();
    }
}
