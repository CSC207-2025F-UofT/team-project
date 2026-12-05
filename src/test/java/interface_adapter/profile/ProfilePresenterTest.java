package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import use_case.view_profile.ViewProfileOutputData;

/** Tests for ProfilePresenter: how each stat is written out, and which screen is shown. */
class ProfilePresenterTest {

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final ProfilePresenter presenter =
            new ProfilePresenter(viewManagerModel, profileViewModel);

    private static ViewProfileOutputData sampleStats() {
        final Map<String, Integer> tried = new TreeMap<>(Map.of("Asia", 3, "Europe", 0));
        final Map<String, Integer> total = new TreeMap<>(Map.of("Asia", 49, "Europe", 46));
        final Map<YearMonth, Integer> months =
                new TreeMap<>(Map.of(YearMonth.of(2026, 10), 1, YearMonth.of(2026, 11), 2));
        final Map<String, Double> topRated = new LinkedHashMap<>();
        topRated.put("Japan", 4.5);
        topRated.put("Thailand", 4.0);
        final Map<String, List<String>> tree = Map.of("Japan", List.of("Sushi", "Ramen"));
        return new ViewProfileOutputData("arnab", 3, 194, tried, total, months, topRated, tree);
    }

    @Test
    void successShowsTheProfileScreen() {
        presenter.prepareSuccessView(sampleStats());

        assertEquals(ProfileViewModel.VIEW_NAME, viewManagerModel.getCurrentViewName());
        assertEquals("arnab", profileViewModel.getState().getUsername());
        assertTrue(profileViewModel.getState().hasStamps());
    }

    @Test
    void countriesLine() {
        presenter.prepareSuccessView(sampleStats());

        assertEquals("3 / 194 countries tried", profileViewModel.getState().getCountriesLine());
    }

    @Test
    void continentLinesWithRoundedPercent() {
        presenter.prepareSuccessView(sampleStats());

        assertEquals(
                List.of("Asia: 3 / 49 (6%)", "Europe: 0 / 46 (0%)"),
                profileViewModel.getState().getContinentLines());
    }

    @Test
    void monthLinesNewestFirstWithSingularStamp() {
        presenter.prepareSuccessView(sampleStats());

        assertEquals(
                List.of("Nov 2026: 2 stamps", "Oct 2026: 1 stamp"),
                profileViewModel.getState().getMonthLines());
    }

    @Test
    void ratingLinesAreNumberedWithOneDecimalAndStampCount() {
        presenter.prepareSuccessView(sampleStats());

        // Japan has 2 dishes in the tree; Thailand has none there, so it shows no count
        assertEquals(
                List.of("1. Japan (4.5 / 5 \u00b7 2 stamps)", "2. Thailand (4.0 / 5)"),
                profileViewModel.getState().getTopRatedLines());
    }

    @Test
    void dishTreeIsPassedThrough() {
        presenter.prepareSuccessView(sampleStats());

        assertEquals(
                List.of("Sushi", "Ramen"),
                profileViewModel.getState().getDishesByCountry().get("Japan"));
    }

    @Test
    void failShowsErrorWithoutChangingScreen() {
        viewManagerModel.setState("home");

        presenter.prepareFailView("Could not find your account. Please log in again.");

        assertEquals(
                "Could not find your account. Please log in again.",
                profileViewModel.getState().getError());
        assertEquals("home", viewManagerModel.getCurrentViewName());
    }
}
