package adapters.browse;

import adapters.browse.BrowseState;
import adapters.browse.BrowseViewModel;
import uses.browse.BrowseOutputBoundary;
import uses.browse.BrowseOutputData;
import uses.browse.ProductSummary;

import java.util.ArrayList;
import java.util.List;

public final class BrowsePresenter implements BrowseOutputBoundary {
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
        for (ProductSummary item : data.getItems()) {
            cards.add(new ProductCard(
                    item.getId(), item.getTitle(), item.getImageUrl(), item.getImageUrls()));
        }
        viewModel.setState(new BrowseState(cards, data.hasMore(), "", true, searchId));
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        BrowseState current = viewModel.getState();
        viewModel.setState(new BrowseState(
                current.getCards(), current.hasMore(), errorMessage, current.isLoadedOnce(),
                current.getSearchId()));
        viewModel.firePropertyChanged();
    }
}
