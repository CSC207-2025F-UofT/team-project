package adapters.browse;

import org.junit.jupiter.api.Test;
import uses.browse.BrowseOutputData;
import uses.browse.ProductSummary;
import uses.browse.SearchKind;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrowsePresenterTest {
    @Test
    void successiveSuccessesAppendCards() {
        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);

        presenter.prepareSuccessView(new BrowseOutputData(
                Collections.singletonList(new ProductSummary("one", "One", "one.jpg")), true));
        presenter.prepareSuccessView(new BrowseOutputData(
                Collections.singletonList(new ProductSummary("two", "Two", "two.jpg")), false));

        BrowseState state = viewModel.getState();
        assertEquals(2, state.getCards().size());
        assertEquals("one", state.getCards().get(0).getId());
        assertEquals("two", state.getCards().get(1).getId());
        assertFalse(state.hasMore());
        assertTrue(state.isLoadedOnce());
        assertEquals("", state.getError());
    }

    @Test
    void newSearchReplacesCards() {
        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        presenter.prepareSuccessView(new BrowseOutputData(
                Collections.singletonList(new ProductSummary("one", "One", "one.jpg")), true, true));
        int firstSearchId = viewModel.getState().getSearchId();

        presenter.prepareSuccessView(new BrowseOutputData(
                Collections.singletonList(new ProductSummary("two", "Two", "two.jpg")), false, true));

        BrowseState state = viewModel.getState();
        assertEquals(1, state.getCards().size());
        assertEquals("two", state.getCards().get(0).getId());
        assertTrue(state.getSearchId() != firstSearchId);
    }

    private static final List<ProductSummary> ONE_ITEM =
            Collections.singletonList(new ProductSummary("one", "One", "one.jpg"));

    private static BrowseState firstBlock(List<ProductSummary> items, boolean hasMore,
                                          SearchKind kind) {
        BrowseViewModel viewModel = new BrowseViewModel();
        new BrowsePresenter(viewModel).prepareSuccessView(
                new BrowseOutputData(items, hasMore, true, kind));
        return viewModel.getState();
    }

    @Test
    void noticeIsEmptyWhileMoreResultsRemain() {
        assertEquals("", firstBlock(ONE_ITEM, true, SearchKind.SIMILARITY).getNotice());
    }

    @Test
    void endOfSimilarityResultsSuggestsBroadeningTheSearch() {
        assertEquals(BrowsePresenter.END_OF_CLOSE_MATCHES,
                firstBlock(ONE_ITEM, false, SearchKind.SIMILARITY).getNotice());
    }

    @Test
    void endOfOtherResultsSaysTheyAreComplete() {
        assertEquals(BrowsePresenter.END_OF_FILTER_MATCHES,
                firstBlock(ONE_ITEM, false, SearchKind.FILTERED).getNotice());
        assertEquals(BrowsePresenter.END_OF_CATALOG,
                firstBlock(ONE_ITEM, false, SearchKind.ALL).getNotice());
    }

    @Test
    void emptyResultsExplainWhyForEachKindOfSearch() {
        List<ProductSummary> none = Collections.emptyList();
        assertEquals(BrowsePresenter.NO_CLOSE_MATCHES,
                firstBlock(none, false, SearchKind.SIMILARITY).getNotice());
        assertEquals(BrowsePresenter.NO_FILTER_MATCHES,
                firstBlock(none, false, SearchKind.FILTERED).getNotice());
        assertEquals(BrowsePresenter.NO_PRODUCTS,
                firstBlock(none, false, SearchKind.ALL).getNotice());
    }

    @Test
    void laterBlocksKeepTheKindOfTheSearchTheyContinue() {
        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        presenter.prepareSuccessView(
                new BrowseOutputData(ONE_ITEM, true, true, SearchKind.SIMILARITY));

        presenter.prepareSuccessView(new BrowseOutputData(Collections.singletonList(
                new ProductSummary("two", "Two", "two.jpg")), false, false, SearchKind.ALL));

        assertEquals(2, viewModel.getState().getCards().size());
        assertEquals(BrowsePresenter.END_OF_CLOSE_MATCHES, viewModel.getState().getNotice());
    }

    @Test
    void failureKeepsTheNotice() {
        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        presenter.prepareSuccessView(
                new BrowseOutputData(ONE_ITEM, false, true, SearchKind.ALL));

        presenter.prepareFailView("Unable to load products. Please try again.");

        assertEquals(BrowsePresenter.END_OF_CATALOG, viewModel.getState().getNotice());
    }

    @Test
    void failureKeepsExistingCards() {
        BrowseViewModel viewModel = new BrowseViewModel();
        BrowsePresenter presenter = new BrowsePresenter(viewModel);
        presenter.prepareSuccessView(new BrowseOutputData(
                Collections.singletonList(new ProductSummary("one", "One", "one.jpg")), true));

        presenter.prepareFailView("Could not load more products");

        BrowseState state = viewModel.getState();
        assertEquals(1, state.getCards().size());
        assertEquals("one", state.getCards().get(0).getId());
        assertEquals("Could not load more products", state.getError());
        assertTrue(state.hasMore());
        assertTrue(state.isLoadedOnce());
    }
}
