package adapters.viewProduct;

import uses.viewProduct.ViewProductOutputBoundary;
import uses.viewProduct.ViewProductOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

/** Formats a product's details for its page: prices, labelled rows and the listing link. */
public final class ViewProductPresenter implements ViewProductOutputBoundary {
    private final ViewProductViewModel viewModel;

    public ViewProductPresenter(ViewProductViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(ViewProductOutputData data) {
        OptionalDouble price = data.getPrice();
        OptionalDouble compareAt = data.getCompareAtPrice();
        boolean discounted = price.isPresent() && compareAt.isPresent()
                && compareAt.getAsDouble() > price.getAsDouble();
        viewModel.setState(ViewProductState.builder()
                .productId(data.getProductId())
                .title(data.getTitle().isEmpty()
                        ? ViewProductViewModel.UNTITLED_TEXT : data.getTitle())
                .priceText(price.isPresent()
                        ? formatPrice(price.getAsDouble(), data.getCurrency())
                        : ViewProductViewModel.NO_PRICE_TEXT)
                .compareAtPriceText(discounted
                        ? formatPrice(compareAt.getAsDouble(), data.getCurrency()) : "")
                .description(data.getDescription())
                .details(detailRows(data))
                .colorHexes(data.getColorHexes())
                .imageUrls(data.getImageUrls())
                .productUrl(data.getProductUrl())
                .productLinkText(linkText(data))
                .build());
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(ViewProductState.builder().error(errorMessage).build());
        viewModel.firePropertyChanged();
    }

    private static List<ProductDetailRow> detailRows(ViewProductOutputData data) {
        List<ProductDetailRow> rows = new ArrayList<>();
        addRow(rows, "Brand", data.getBrand());
        addRow(rows, "Category", data.getCategory());
        addRow(rows, "Materials", String.join(", ", data.getMaterials()));
        addRow(rows, "Features", String.join("\n", data.getKeyFeatures()));
        addRow(rows, "Availability", humanize(data.getAvailability()));
        addRow(rows, "Sold by", data.getRetailer());
        return rows;
    }

    private static void addRow(List<ProductDetailRow> rows, String label, String value) {
        if (!value.isEmpty()) {
            rows.add(new ProductDetailRow(label, value));
        }
    }

    private static String linkText(ViewProductOutputData data) {
        if (data.getProductUrl().isEmpty()) {
            return "";
        }
        return data.getRetailer().isEmpty() ? "View listing" : "View on " + data.getRetailer();
    }

    /** Formats a price such as "$12.99" or "12.99 SEK". */
    static String formatPrice(double amount, String currency) {
        String number = String.format(Locale.ROOT, "%.2f", amount);
        String code = currency.toUpperCase(Locale.ROOT);
        switch (code) {
            case "":
            case "USD":
            case "CAD":
            case "AUD":
                return "$" + number;
            case "EUR":
                return "€" + number;
            case "GBP":
                return "£" + number;
            default:
                return number + " " + code;
        }
    }

    /** Turns a catalog value such as "in_stock" or "InStock" into "In stock". */
    static String humanize(String value) {
        String spaced = value.replaceAll("([a-z])([A-Z])", "$1 $2")
                .replace('_', ' ').replace('-', ' ').trim().replaceAll(" +", " ");
        if (spaced.isEmpty()) {
            return "";
        }
        String lower = spaced.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
