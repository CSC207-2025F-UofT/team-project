package interface_adapter;

import interface_adapter.body_code_search.SearchState;
import interface_adapter.body_code_search.SearchViewModel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class DialogActivationControllerTest {

    /**
     * Tests to ensure closing and opening the search dialog does not impact its state.
     */
    @Test
    void testHidingAndShowingDialogPreservesSearchMode() {
        SearchViewModel searchViewModel = new SearchViewModel();
        searchViewModel.setState(new SearchState(SearchState.SearchModes.SMALL_BODY, true));
        DialogActivationController controller = new DialogActivationController(searchViewModel);

        controller.deactivateDialog();
        assertFalse(searchViewModel.getState().getIsDisplayed());
        assertEquals(SearchState.SearchModes.SMALL_BODY, searchViewModel.getState().getSearchMode());

        controller.activateDialog();
        assertTrue(searchViewModel.getState().getIsDisplayed());
        assertEquals(SearchState.SearchModes.SMALL_BODY, searchViewModel.getState().getSearchMode());
    }
}