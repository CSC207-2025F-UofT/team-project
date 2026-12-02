package adapters.browse;

import lombok.Value;

/** The filter values as the user typed them; blank means no filter. */
@Value
public class FilterForm {
    String category;
    String gender;
    String minPrice;
    String maxPrice;

    public static FilterForm empty() {
        return new FilterForm("", "", "", "");
    }
}
