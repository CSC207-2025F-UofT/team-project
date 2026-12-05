package interface_adapter.add_stamp;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.search_dish.SearchDishOutputData;

class SearchDishPresenterTest {
    private AddStampViewModel viewModel;
    private SearchDishPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new AddStampViewModel();
        presenter = new SearchDishPresenter(viewModel);
    }

    @Test
    void successCopiesSuggestionsForTheView() {
        presenter.prepareSuccessView(
                new SearchDishOutputData(
                        List.of(
                                new SearchDishOutputData.Suggestion(
                                        "53191", "Pad Thai", "THA", "Thailand", "Seafood", "img"),
                                new SearchDishOutputData.Suggestion(
                                        "9", "Mystery Stew", null, null, "Misc", null))));

        List<DishSuggestion> shown = viewModel.getState().getSuggestions();
        assertEquals(2, shown.size());
        assertEquals("Pad Thai", shown.get(0).getDishName());
        assertEquals("THA", shown.get(0).getCountryCode());
        assertEquals("Thailand", shown.get(0).getCountryName());
        assertNull(shown.get(1).getCountryCode());
        assertFalse(viewModel.getState().isManualMode());
    }

    @Test
    void noResultsKeepsSearchingWithoutSwitchingMode() {
        presenter.prepareNoResultsView("zzzz");

        assertFalse(viewModel.getState().isManualMode());
        assertTrue(viewModel.getState().getSuggestions().isEmpty());
        assertEquals(
                "No matches for 'zzzz'. Keep typing, or tick Enter manually.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void apiUnavailableSwitchesToManualMode() {
        presenter.prepareApiUnavailableView("Couldn't reach TheMealDB. Enter the dish manually.");

        assertTrue(viewModel.getState().isManualMode());
        assertEquals(
                "Couldn't reach TheMealDB. Enter the dish manually.",
                viewModel.getState().getErrorMessage());
    }

    @Test
    void newSearchClearsOldSuccessMessage() {
        viewModel.getState().setSuccessMessage("Stamped Pad Thai.");

        presenter.prepareSuccessView(new SearchDishOutputData(List.of()));

        assertEquals("", viewModel.getState().getSuccessMessage());
    }

    @Test
    void resultsDoNotUntickManualModeTheUserPicked() {
        viewModel.getState().setManualMode(true);

        presenter.prepareSuccessView(
                new SearchDishOutputData(
                        List.of(
                                new SearchDishOutputData.Suggestion(
                                        "53191",
                                        "Pad Thai",
                                        "THA",
                                        "Thailand",
                                        "Seafood",
                                        "img"))));

        assertTrue(viewModel.getState().isManualMode());
    }
}
