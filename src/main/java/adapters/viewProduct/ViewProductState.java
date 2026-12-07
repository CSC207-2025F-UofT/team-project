package adapters.viewProduct;

import lombok.Builder;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the product page shows. Text is never null (empty when not shown) and the lists cannot
 * be changed. A non-empty error means the product could not be loaded.
 */
@Getter
public final class ViewProductState {
    private final String productId;
    private final String title;
    private final String priceText;
    /** The original price, shown struck through; empty unless the item is discounted. */
    private final String compareAtPriceText;
    private final String description;
    private final List<ProductDetailRow> details;
    /** Six-digit hex RGB codes to draw as swatches. */
    private final List<String> colorHexes;
    private final List<String> imageUrls;
    private final String productUrl;
    /** Text for the link to the listing, such as "View on shop.com". */
    private final String productLinkText;
    private final String error;

    // Callers use the generated builder, which names every field, so the long parameter
    // list is never written out by hand.
    @SuppressWarnings("checkstyle:ParameterNumber")
    @Builder
    private ViewProductState(String productId, String title, String priceText,
                             String compareAtPriceText, String description,
                             List<ProductDetailRow> details, List<String> colorHexes,
                             List<String> imageUrls, String productUrl, String productLinkText,
                             String error) {
        this.productId = text(productId);
        this.title = text(title);
        this.priceText = text(priceText);
        this.compareAtPriceText = text(compareAtPriceText);
        this.description = text(description);
        this.details = copy(details);
        this.colorHexes = copy(colorHexes);
        this.imageUrls = copy(imageUrls);
        this.productUrl = text(productUrl);
        this.productLinkText = text(productLinkText);
        this.error = text(error);
    }

    /** The state before any product has been opened. */
    public static ViewProductState empty() {
        return builder().build();
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static <T> List<T> copy(List<T> values) {
        return values == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(values));
    }
}
