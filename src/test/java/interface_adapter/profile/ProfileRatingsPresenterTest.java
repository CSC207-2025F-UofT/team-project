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

/**
 * Tests for the "Your ratings" section of the Profile: every rated country, with its stamp count.
 */
class ProfileRatingsPresenterTest {

    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final ProfilePresenter presenter =
            new ProfilePresenter(new ViewManagerModel(), profileViewModel);

    private static ViewProfileOutputData stats(
            Map<String, Double> ratings, Map<String, List<String>> dishes) {
        return new ViewProfileOutputData(
                "arnab",
                ratings.size(),
                194,
                new TreeMap<>(Map.of("Asia", 1)),
                new TreeMap<>(Map.of("Asia", 49)),
                new TreeMap<>(Map.of(YearMonth.of(2026, 11), 1)),
                ratings,
                dishes);
    }

    @Test
    void everyRatedCountryIsListedWithItsStampCount() {
        final Map<String, Double> ratings = new LinkedHashMap<>();
        ratings.put("Bangladesh", 5.0);
        ratings.put("Japan", 4.5);
        ratings.put("Thailand", 4.0);
        ratings.put("Italy", 3.0);
        final Map<String, List<String>> dishes =
                new TreeMap<>(
                        Map.of(
                                "Bangladesh", List.of("Biryani"),
                                "Japan", List.of("Sushi", "Ramen"),
                                "Thailand", List.of("Pad Thai"),
                                "Italy", List.of("Pizza")));

        presenter.prepareSuccessView(stats(ratings, dishes));

        assertEquals(
                List.of(
                        "1. Bangladesh (5.0 / 5 · 1 stamp)",
                        "2. Japan (4.5 / 5 · 2 stamps)",
                        "3. Thailand (4.0 / 5 · 1 stamp)",
                        "4. Italy (3.0 / 5 · 1 stamp)"),
                profileViewModel.getState().getTopRatedLines());
    }

    @Test
    void countryMissingFromTheDishTreeShowsNoStampCount() {
        final Map<String, Double> ratings = new LinkedHashMap<>();
        ratings.put("Japan", 4.5);

        presenter.prepareSuccessView(stats(ratings, Map.of()));

        assertEquals(List.of("1. Japan (4.5 / 5)"), profileViewModel.getState().getTopRatedLines());
    }
}
