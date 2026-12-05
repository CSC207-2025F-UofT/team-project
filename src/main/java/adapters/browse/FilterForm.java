package adapters.browse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The filter values as the user entered them; blank or empty means no filter. */
public final class FilterForm {
    private final String searchText;
    private final List<String> colors;
    private final String gender;
    private final String minPrice;
    private final String maxPrice;

    /**
     * @param searchText free text for semantic search
     * @param colors the chosen colors as hex codes, such as {@code #1a2b3c}
     * @param gender the chosen gender, or blank for any
     * @param minPrice the minimum price as typed
     * @param maxPrice the maximum price as typed
     */
    public FilterForm(String searchText, List<String> colors, String gender,
                      String minPrice, String maxPrice) {
        this.searchText = searchText;
        this.colors = colors == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(colors));
        this.gender = gender;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
    }

    public static FilterForm empty() {
        return new FilterForm("", Collections.emptyList(), "", "", "");
    }

    public String getSearchText() {
        return searchText;
    }

    public List<String> getColors() {
        return colors;
    }

    public String getGender() {
        return gender;
    }

    public String getMinPrice() {
        return minPrice;
    }

    public String getMaxPrice() {
        return maxPrice;
    }
}
