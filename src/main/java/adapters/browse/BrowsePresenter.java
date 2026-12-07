package adapters.browse;

import uses.browse.BrowseOutputBoundary;
import uses.browse.BrowseOutputData;
import uses.browse.ProductSummary;
import uses.browse.SearchKind;

import java.util.ArrayList;
import java.util.List;

/**
 * Presenter for the browse use case, which loads products a block at a time using the user's search
 * and filters: turns its results into view state.
 */
public final class BrowsePresenter implements BrowseOutputBoundary {
    static final String NO_CLOSE_MATCHES =
            "No close matches. Try different words or fewer colors.";
    static final String NO_FILTER_MATCHES =
            "No products match these filters. Try a wider price range or another gender.";
    static final String NO_PRODUCTS = "No products are available right now.";
    static final String END_OF_CLOSE_MATCHES =
            "That's all the close matches. Try different words or fewer colors.";
    static final String END_OF_FILTER_MATCHES = "That's every product matching these filters.";
    static final String END_OF_CATALOG = "You've reached the end of the catalog.";

    private final BrowseViewModel viewModel;

    public BrowsePresenter(BrowseViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(BrowseOutputData data) {
        BrowseState current = viewModel.getState();
        List<ProductCard> cards = data.isFirstBlock()
                ? new ArrayList<>()
                : new ArrayList<>(current.getCards());
        int searchId = data.isFirstBlock() ? current.getSearchId() + 1 : current.getSearchId();
        // Later blocks continue the search that the first block started.
        SearchKind searchKind = data.isFirstBlock()
                ? data.getSearchKind()
                : current.getSearchKind();
        for (ProductSummary item : data.getItems()) {
            cards.add(new ProductCard(
                    item.getId(), item.getTitle(), item.getImageUrl(), item.getImageUrls()));
        }
        String notice = notice(cards.isEmpty(), data.hasMore(), searchKind);
        viewModel.setState(new BrowseState(
                cards, data.hasMore(), "", true, searchId, searchKind, notice));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        BrowseState current = viewModel.getState();
        viewModel.setState(new BrowseState(
                current.getCards(), current.hasMore(), errorMessage, current.isLoadedOnce(),
                current.getSearchId(), current.getSearchKind(), current.getNotice()));
        viewModel.firePropertyChanged();
    }

    private static String notice(boolean empty, boolean hasMore, SearchKind searchKind) {
        if (empty) {
            switch (searchKind) {
                case SIMILARITY:
                    return NO_CLOSE_MATCHES;
                case FILTERED:
                    return NO_FILTER_MATCHES;
                default:
                    return NO_PRODUCTS;
            }
        }
        if (hasMore) {
            return "";
        }
        switch (searchKind) {
            case SIMILARITY:
                return END_OF_CLOSE_MATCHES;
            case FILTERED:
                return END_OF_FILTER_MATCHES;
            default:
                return END_OF_CATALOG;
        }
    }
}
