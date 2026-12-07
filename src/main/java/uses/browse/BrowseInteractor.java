package uses.browse;

import entity.Product;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Interactor for the browse use case, which loads products a block at a time using the user's
 * search and filters.
 */
public final class BrowseInteractor implements BrowseInputBoundary {
    private static final String LOAD_ERROR = "Unable to load products. Please try again.";
    private static final String INVALID_PRICE = "Prices must be numbers of 0 or more.";
    private static final String INVALID_PRICE_RANGE =
            "Minimum price cannot be greater than maximum price.";
    /** The most colors a user can match at once. */
    public static final int MAX_COLORS = 3;
    /** The longest search text accepted, in characters. */
    public static final int MAX_SEARCH_LENGTH = 200;
    private static final Pattern HEX_COLOR = Pattern.compile("#[0-9a-f]{6}");
    private static final String INVALID_COLOR = "Colors must be six-digit hex codes like #1a2b3c.";
    private static final String TOO_MANY_COLORS =
            "You can match up to " + MAX_COLORS + " colors at once.";
    private static final String SEARCH_TOO_LONG =
            "Search text can be at most " + MAX_SEARCH_LENGTH + " characters.";

    private final BrowseDataAccessInterface dataAccess;
    private final BrowseOutputBoundary presenter;

    public BrowseInteractor(BrowseDataAccessInterface dataAccess, BrowseOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(BrowseInputData inputData) {
        BrowseFilters filters = null;
        if (inputData.isFirstBlock()) {
            try {
                filters = toFilters(inputData);
            } catch (IllegalArgumentException exception) {
                presenter.prepareFailView(exception.getMessage());
                return;
            }
        }
        try {
            ProductBlock block = inputData.isFirstBlock()
                    ? dataAccess.loadFirstBlock(inputData.getBlockSize(), filters)
                    : dataAccess.loadNextBlock();

            List<ProductSummary> items = new ArrayList<>();
            for (Product product : block.getProducts()) {
                if (product != null) {
                    items.add(ProductSummaryMapper.toSummary(product));
                }
            }
            SearchKind searchKind = filters == null ? SearchKind.ALL : SearchKind.of(filters);
            presenter.prepareSuccessView(new BrowseOutputData(
                    items, block.hasMore(), inputData.isFirstBlock(), searchKind));
        } catch (RuntimeException exception) {
            presenter.prepareFailView(LOAD_ERROR);
        }
    }

    private BrowseFilters toFilters(BrowseInputData inputData) {
        Double min = parsePrice(inputData.getMinPrice());
        Double max = parsePrice(inputData.getMaxPrice());
        if (min != null && max != null && min > max) {
            throw new IllegalArgumentException(INVALID_PRICE_RANGE);
        }
        return new BrowseFilters(parseSearchText(inputData.getSearchText()),
                parseColors(inputData.getColors()), inputData.getGender(), min, max);
    }

    private String parseSearchText(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.length() > MAX_SEARCH_LENGTH) {
            throw new IllegalArgumentException(SEARCH_TOO_LONG);
        }
        return trimmed;
    }

    /** Ignores blank entries and duplicates, and normalizes colors to lowercase #rrggbb. */
    private List<String> parseColors(List<String> colors) {
        Set<String> result = new LinkedHashSet<>();
        for (String color : colors) {
            if (color == null || color.trim().isEmpty()) {
                continue;
            }
            String value = color.trim().toLowerCase(Locale.ROOT);
            if (!value.startsWith("#")) {
                value = "#" + value;
            }
            if (!HEX_COLOR.matcher(value).matches()) {
                throw new IllegalArgumentException(INVALID_COLOR);
            }
            result.add(value);
        }
        if (result.size() > MAX_COLORS) {
            throw new IllegalArgumentException(TOO_MANY_COLORS);
        }
        return new ArrayList<>(result);
    }

    private Double parsePrice(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        double price;
        try {
            price = Double.parseDouble(text.trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(INVALID_PRICE);
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException(INVALID_PRICE);
        }
        return price;
    }
}
