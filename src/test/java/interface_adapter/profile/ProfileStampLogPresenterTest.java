package interface_adapter.profile;

import static org.junit.jupiter.api.Assertions.*;

import interface_adapter.ViewManagerModel;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import use_case.view_profile.StampSummary;
import use_case.view_profile.ViewProfileOutputData;

/**
 * Tests for the "Your stamps" section of the Profile: tree labels and the details shown for each
 * stamp.
 */
class ProfileStampLogPresenterTest {

    private final ProfileViewModel profileViewModel = new ProfileViewModel();
    private final ProfilePresenter presenter =
            new ProfilePresenter(new ViewManagerModel(), profileViewModel);

    private void show(Map<String, List<StampSummary>> stamps) {
        presenter.prepareSuccessView(
                new ViewProfileOutputData(
                        "arnab",
                        stamps.size(),
                        194,
                        new TreeMap<>(Map.of("Asia", 1)),
                        new TreeMap<>(Map.of("Asia", 49)),
                        new TreeMap<>(Map.of(YearMonth.of(2026, 11), 1)),
                        new LinkedHashMap<>(),
                        Map.of(),
                        1,
                        null,
                        null,
                        stamps));
    }

    @Test
    void eachStampIsLabelledWithItsDishAndDate() {
        show(
                Map.of(
                        "Bangladesh",
                        List.of(
                                new StampSummary(
                                        "s1",
                                        "Biryani",
                                        LocalDate.of(2026, 11, 3),
                                        "HOME",
                                        null,
                                        5,
                                        null))));

        assertEquals(
                Map.of("Bangladesh", Map.of("s1", "Biryani · Nov 3")),
                profileViewModel.getState().getStampLabelsByCountry());
    }

    @Test
    void detailsListEveryFieldThatHasAValue() {
        show(
                Map.of(
                        "Japan",
                        List.of(
                                new StampSummary(
                                        "s2",
                                        "Ramen",
                                        LocalDate.of(2026, 11, 2),
                                        "RESTAURANT",
                                        "Kinton Ramen",
                                        4,
                                        "Spicy miso"))));

        assertEquals(
                List.of(
                        "Ramen",
                        "Japan",
                        "Date: Nov 2, 2026",
                        "Place: Restaurant",
                        "Restaurant: Kinton Ramen",
                        "Rating: 4 / 5",
                        "Notes: Spicy miso"),
                profileViewModel.getState().getStampDetails().get("s2"));
    }

    @Test
    void emptyRestaurantAndNotesAreLeftOut() {
        show(
                Map.of(
                        "Bangladesh",
                        List.of(
                                new StampSummary(
                                        "s1",
                                        "Biryani",
                                        LocalDate.of(2026, 11, 3),
                                        "HOME",
                                        "",
                                        5,
                                        null))));

        assertEquals(
                List.of(
                        "Biryani",
                        "Bangladesh",
                        "Date: Nov 3, 2026",
                        "Place: Home",
                        "Rating: 5 / 5"),
                profileViewModel.getState().getStampDetails().get("s1"));
    }
}
