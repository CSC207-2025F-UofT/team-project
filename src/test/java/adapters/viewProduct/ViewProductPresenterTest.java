package adapters.viewProduct;

import org.junit.jupiter.api.Test;
import uses.viewProduct.ViewProductOutputData;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewProductPresenterTest {
    private final ViewProductViewModel viewModel = new ViewProductViewModel();
    private final ViewProductPresenter presenter = new ViewProductPresenter(viewModel);

    @Test
    void successShowsFormattedDetailsAndNotifiesListeners() {
        int[] notifications = {0};
        viewModel.addPropertyChangeListener(event -> notifications[0]++);

        presenter.prepareSuccessView(ViewProductOutputData.builder()
                .productId("p1").title("Linen Shirt").description("Airy.")
                .brand("Acme").category("Shirts")
                .materials(Arrays.asList("Linen", "Cotton"))
                .keyFeatures(Arrays.asList("Relaxed fit", "Pockets"))
                .availability("in_stock").retailer("shop.com").productUrl("https://shop.com/p1")
                .price(OptionalDouble.of(40)).compareAtPrice(OptionalDouble.of(55.5))
                .currency("usd")
                .colorHexes(Collections.singletonList("FF0000"))
                .imageUrls(Collections.singletonList("https://img/p1.jpg"))
                .build());

        ViewProductState state = viewModel.getState();
        assertEquals(1, notifications[0]);
        assertEquals("p1", state.getProductId());
        assertEquals("Linen Shirt", state.getTitle());
        assertEquals("$40.00", state.getPriceText());
        assertEquals("$55.50", state.getCompareAtPriceText());
        assertEquals("Airy.", state.getDescription());
        assertEquals(Arrays.asList("Brand", "Category", "Materials", "Features", "Availability",
                "Sold by"), labels(state.getDetails()));
        assertEquals("Linen, Cotton", state.getDetails().get(2).getValue());
        assertEquals("Relaxed fit\nPockets", state.getDetails().get(3).getValue());
        assertEquals("In stock", state.getDetails().get(4).getValue());
        assertEquals("View on shop.com", state.getProductLinkText());
        assertEquals("https://shop.com/p1", state.getProductUrl());
        assertEquals(Collections.singletonList("FF0000"), state.getColorHexes());
        assertEquals(Collections.singletonList("https://img/p1.jpg"), state.getImageUrls());
        assertEquals("", state.getError());
    }

    @Test
    void emptyDetailsAreLeftOutAndFallbacksAreShown() {
        presenter.prepareSuccessView(ViewProductOutputData.builder().productId("p1").build());

        ViewProductState state = viewModel.getState();
        assertEquals(ViewProductViewModel.UNTITLED_TEXT, state.getTitle());
        assertEquals(ViewProductViewModel.NO_PRICE_TEXT, state.getPriceText());
        assertEquals("", state.getCompareAtPriceText());
        assertTrue(state.getDetails().isEmpty());
        assertEquals("", state.getProductLinkText());
    }

    @Test
    void originalPriceIsShownOnlyWhenHigherThanThePrice() {
        presenter.prepareSuccessView(ViewProductOutputData.builder().productId("p1")
                .price(OptionalDouble.of(40)).compareAtPrice(OptionalDouble.of(40))
                .currency("EUR").build());

        assertEquals("€40.00", viewModel.getState().getPriceText());
        assertEquals("", viewModel.getState().getCompareAtPriceText());
    }

    @Test
    void listingWithoutRetailerGetsGenericLinkText() {
        presenter.prepareSuccessView(ViewProductOutputData.builder().productId("p1")
                .productUrl("https://shop.com/p1").build());

        assertEquals("View listing", viewModel.getState().getProductLinkText());
    }

    @Test
    void failureShowsTheMessageAndClearsTheProduct() {
        presenter.prepareSuccessView(ViewProductOutputData.builder().productId("p1").build());

        presenter.prepareFailView("Could not load this item. Please try again.");

        ViewProductState state = viewModel.getState();
        assertEquals("Could not load this item. Please try again.", state.getError());
        assertEquals("", state.getProductId());
        assertTrue(state.getDetails().isEmpty());
    }

    @Test
    void pricesAreFormattedPerCurrency() {
        assertEquals("$5.00", ViewProductPresenter.formatPrice(5, ""));
        assertEquals("$5.10", ViewProductPresenter.formatPrice(5.1, "CAD"));
        assertEquals("£5.00", ViewProductPresenter.formatPrice(5, "GBP"));
        assertEquals("5.00 SEK", ViewProductPresenter.formatPrice(5, "sek"));
    }

    @Test
    void catalogValuesAreHumanized() {
        assertEquals("In stock", ViewProductPresenter.humanize("in_stock"));
        assertEquals("In stock", ViewProductPresenter.humanize("InStock"));
        assertEquals("Out of stock", ViewProductPresenter.humanize("OUT-OF-STOCK"));
        assertEquals("", ViewProductPresenter.humanize(" "));
    }

    private static List<String> labels(List<ProductDetailRow> rows) {
        String[] labels = new String[rows.size()];
        for (int index = 0; index < rows.size(); index++) {
            labels[index] = rows.get(index).getLabel();
        }
        return Arrays.asList(labels);
    }
}
