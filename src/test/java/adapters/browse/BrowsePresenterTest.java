package adapters.browse;

import org.junit.jupiter.api.Test;
import uses.browse.BrowseOutputData;
import uses.browse.ProductSummary;

import java.util.Collections;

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
