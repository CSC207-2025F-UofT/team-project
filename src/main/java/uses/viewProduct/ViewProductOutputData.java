package uses.viewProduct;

import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

/**
 * The details shown on a product's page. Text fields are never null (empty when unknown), and
 * the lists are never null and cannot be changed.
 */
@Getter
public final class ViewProductOutputData {
    private final String productId;
    private final String title;
    private final String description;
    private final String brand;
    private final String category;
    /** The price of the offer shown, if it has one. */
    private final OptionalDouble price;
    /** The offer's original price, if it has one. */
    private final OptionalDouble compareAtPrice;
    private final String currency;
    /** The retailer selling the offer shown, such as a domain name. */
    private final String retailer;
    /** The offer's listing URL. */
    private final String productUrl;
    private final String availability;
    private final List<String> materials;
    private final List<String> keyFeatures;
    /** Six-digit hex RGB codes, the most prominent colour first. */
    private final List<String> colorHexes;
    /** Image URLs to try in order. */
    private final List<String> imageUrls;

    // Callers use the generated builder, which names every field, so the long parameter
    // list is never written out by hand.
    @SuppressWarnings("checkstyle:ParameterNumber")
    @Builder
    private ViewProductOutputData(String productId, String title, String description,
                                  String brand, String category, OptionalDouble price,
                                  OptionalDouble compareAtPrice, String currency,
                                  String retailer, String productUrl, String availability,
                                  List<String> materials, List<String> keyFeatures,
                                  List<String> colorHexes, List<String> imageUrls) {
        this.productId = text(productId);
        this.title = text(title);
        this.description = text(description);
        this.brand = text(brand);
        this.category = text(category);
        this.price = price == null ? OptionalDouble.empty() : price;
        this.compareAtPrice = compareAtPrice == null ? OptionalDouble.empty() : compareAtPrice;
        this.currency = text(currency);
        this.retailer = text(retailer);
        this.productUrl = text(productUrl);
        this.availability = text(availability);
        this.materials = copy(materials);
        this.keyFeatures = copy(keyFeatures);
        this.colorHexes = copy(colorHexes);
        this.imageUrls = copy(imageUrls);
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static List<String> copy(List<String> values) {
        return values == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(values));
    }
}
