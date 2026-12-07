package uses.viewProduct;

import entity.Product;
import uses.browse.ProductSummaryMapper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Turns a {@link Product} into the {@link ViewProductOutputData} its page shows. Holds the
 * rules for which details are shown: the cheapest priced offer, the first named brand, and
 * colours from most to least prominent.
 */
final class ProductDetailsMapper {
    private static final Pattern HEX_COLOR = Pattern.compile("[0-9A-Fa-f]{6}");

    private ProductDetailsMapper() {
    }

    static ViewProductOutputData toOutputData(Product product) {
        Product.Offer offer = chooseOffer(product.getOffers());
        Product.Price price = offer == null ? null : offer.getPrice();
        ViewProductOutputData.ViewProductOutputDataBuilder builder = ViewProductOutputData.builder()
                .productId(product.getId())
                .title(trim(product.getTitle()))
                .description(trim(product.getDescription()))
                .brand(firstBrandName(product.getBrands()))
                .category(product.getCategory() == null
                        ? "" : trim(product.getCategory().getTitle()))
                .materials(cleanTexts(product.getMaterials()))
                .keyFeatures(cleanTexts(product.getKeyFeatures()))
                .colorHexes(colorHexes(product.getColors()))
                .imageUrls(ProductSummaryMapper.toSummary(product).getImageUrls());
        if (offer != null) {
            builder.retailer(trim(offer.getDomain()))
                    .productUrl(trim(offer.getUrl()))
                    .availability(trim(offer.getAvailability()));
        }
        if (price != null) {
            builder.price(positive(price.getPrice()))
                    .compareAtPrice(positive(price.getCompareAtPrice()))
                    .currency(trim(price.getCurrency()));
        }
        return builder.build();
    }

    /** The cheapest offer that has a price, or else the first offer, or null if there are none. */
    private static Product.Offer chooseOffer(List<Product.Offer> offers) {
        if (offers == null) {
            return null;
        }
        Product.Offer cheapest = null;
        Product.Offer first = null;
        for (Product.Offer offer : offers) {
            if (offer == null) {
                continue;
            }
            if (first == null) {
                first = offer;
            }
            if (positive(priceOf(offer)).isPresent()
                    && (cheapest == null || priceOf(offer) < priceOf(cheapest))) {
                cheapest = offer;
            }
        }
        return cheapest != null ? cheapest : first;
    }

    private static Double priceOf(Product.Offer offer) {
        return offer.getPrice() == null ? null : offer.getPrice().getPrice();
    }

    private static OptionalDouble positive(Double value) {
        return value == null || value.isNaN() || value <= 0
                ? OptionalDouble.empty()
                : OptionalDouble.of(value);
    }

    private static String firstBrandName(List<Product.Brand> brands) {
        if (brands != null) {
            for (Product.Brand brand : brands) {
                if (brand != null && !trim(brand.getName()).isEmpty()) {
                    return trim(brand.getName());
                }
            }
        }
        return "";
    }

    private static List<String> colorHexes(List<Product.Color> colors) {
        List<Product.Color> sorted = new ArrayList<>();
        if (colors != null) {
            for (Product.Color color : colors) {
                if (color != null && color.getHex() != null) {
                    sorted.add(color);
                }
            }
        }
        sorted.sort(Comparator.comparingDouble(ProductDetailsMapper::percentage).reversed());
        Set<String> hexes = new LinkedHashSet<>();
        for (Product.Color color : sorted) {
            String hex = color.getHex().trim();
            if (hex.startsWith("#")) {
                hex = hex.substring(1);
            }
            if (HEX_COLOR.matcher(hex).matches()) {
                hexes.add(hex.toUpperCase(Locale.ROOT));
            }
        }
        return new ArrayList<>(hexes);
    }

    private static double percentage(Product.Color color) {
        return color.getPercentage() == null ? 0 : color.getPercentage();
    }

    private static List<String> cleanTexts(List<String> values) {
        Set<String> cleaned = new LinkedHashSet<>();
        if (values != null) {
            for (String value : values) {
                if (!trim(value).isEmpty()) {
                    cleaned.add(trim(value));
                }
            }
        }
        return new ArrayList<>(cleaned);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
