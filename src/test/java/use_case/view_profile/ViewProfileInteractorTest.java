package use_case.view_profile;

import static org.junit.jupiter.api.Assertions.*;

import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import entities.User;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for the View Profile use case: every stat on the Profile screen, and the empty state. */
class ViewProfileInteractorTest {

    /** A fake presenter that records what the interactor told it. */
    private static class FakePresenter implements ViewProfileOutputBoundary {
        private ViewProfileOutputData stats;
        private String error;

        @Override
        public void prepareSuccessView(ViewProfileOutputData outputData) {
            stats = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    /** A small set of countries, so the totals are easy to check. */
    private static class FakeCountries implements ViewProfileCountryDataAccessInterface {
        @Override
        public Map<String, String> getCountryNamesByCode() {
            final Map<String, String> names = new LinkedHashMap<>();
            names.put("JPN", "Japan");
            names.put("THA", "Thailand");
            names.put("ITA", "Italy");
            names.put("FRA", "France");
            names.put("MEX", "Mexico");
            return names;
        }

        @Override
        public Map<String, String> getRegionByCode() {
            return Map.of(
                    "JPN",
                    "Asia",
                    "THA",
                    "Asia",
                    "ITA",
                    "Europe",
                    "FRA",
                    "Europe",
                    "MEX",
                    "North America");
        }
    }

    private final User arnab = new User("user-1", "arnab", "pw");
    private final Passport passport = new Passport("user-1");
    private final FakePresenter presenter = new FakePresenter();
    private final ViewProfileInteractor interactor =
            new ViewProfileInteractor(
                    username -> "arnab".equals(username) ? arnab : null,
                    userId -> passport,
                    new FakeCountries(),
                    presenter);

    private void stamp(String dishName, String countryCode, LocalDate date, int rating) {
        final Dish dish = new Dish(null, dishName, countryCode, null, null, null, true);
        passport.addStamp(
                new DishStamp(dishName + date, dish, date, PlaceType.HOME, rating, null, null));
    }

    @Test
    void unknownUserFails() {
        interactor.execute(new ViewProfileInputData("nobody"));

        assertEquals("Could not find your account. Please log in again.", presenter.error);
        assertNull(presenter.stats);
    }

    @Test
    void noStampsGivesAnEmptyProfile() {
        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals("arnab", presenter.stats.getUsername());
        assertFalse(presenter.stats.hasStamps());
        assertEquals(0, presenter.stats.getCountriesTried());
        assertEquals(5, presenter.stats.getTotalCountries());
        assertTrue(presenter.stats.getStampsByMonth().isEmpty());
        assertTrue(presenter.stats.getTopRatedCountries().isEmpty());
        assertTrue(presenter.stats.getDishesByCountry().isEmpty());
    }

    @Test
    void countsEachCountryOnce() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Ramen", "JPN", LocalDate.of(2026, 11, 2), 4);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 3), 3);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertTrue(presenter.stats.hasStamps());
        assertEquals(2, presenter.stats.getCountriesTried());
    }

    @Test
    void countsCountriesPerContinentIncludingUntriedOnes() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Pad Thai", "THA", LocalDate.of(2026, 11, 2), 4);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 3), 3);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(
                Map.of("Asia", 2, "Europe", 1, "North America", 0),
                presenter.stats.getTriedByRegion());
        assertEquals(
                Map.of("Asia", 2, "Europe", 2, "North America", 1),
                presenter.stats.getTotalByRegion());
        assertEquals(
                List.of("Asia", "Europe", "North America"),
                List.copyOf(presenter.stats.getTriedByRegion().keySet()));
    }

    @Test
    void countsStampsPerMonthOldestFirst() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Ramen", "JPN", LocalDate.of(2026, 9, 2), 4);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 20), 3);

        interactor.execute(new ViewProfileInputData("arnab"));

        final Map<YearMonth, Integer> months = presenter.stats.getStampsByMonth();
        assertEquals(
                List.of(YearMonth.of(2026, 9), YearMonth.of(2026, 11)),
                List.copyOf(months.keySet()));
        assertEquals(1, months.get(YearMonth.of(2026, 9)));
        assertEquals(2, months.get(YearMonth.of(2026, 11)));
    }

    @Test
    void topRatedUsesTheAverageRatingBestFirst() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Ramen", "JPN", LocalDate.of(2026, 11, 2), 3);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 3), 5);
        stamp("Croissant", "FRA", LocalDate.of(2026, 11, 4), 2);

        interactor.execute(new ViewProfileInputData("arnab"));

        final Map<String, Double> topRated = presenter.stats.getTopRatedCountries();
        assertEquals(List.of("Italy", "Japan", "France"), List.copyOf(topRated.keySet()));
        assertEquals(4.0, topRated.get("Japan"));
    }

    @Test
    void ratingsRankEveryCountry() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Pad Thai", "THA", LocalDate.of(2026, 11, 2), 4);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 3), 3);
        stamp("Tacos", "MEX", LocalDate.of(2026, 11, 4), 2);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(
                List.of("Japan", "Thailand", "Italy", "Mexico"),
                List.copyOf(presenter.stats.getTopRatedCountries().keySet()));
    }

    @Test
    void topRatedTieGoesToTheCountryWithMoreStamps() {
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 1), 4);
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 2), 4);
        stamp("Ramen", "JPN", LocalDate.of(2026, 11, 3), 4);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(
                List.of("Japan", "Italy"),
                List.copyOf(presenter.stats.getTopRatedCountries().keySet()));
    }

    @Test
    void dishTreeGroupsDishesByCountryAToZ() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Pasta", "ITA", LocalDate.of(2026, 11, 2), 3);
        stamp("Ramen", "JPN", LocalDate.of(2026, 11, 3), 4);

        interactor.execute(new ViewProfileInputData("arnab"));

        final Map<String, List<String>> tree = presenter.stats.getDishesByCountry();
        assertEquals(List.of("Italy", "Japan"), List.copyOf(tree.keySet()));
        assertEquals(List.of("Sushi", "Ramen"), tree.get("Japan"));
        assertEquals(List.of("Pasta"), tree.get("Italy"));
    }

    @Test
    void topRatedFullTieGoesAlphabetically() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 4);
        stamp("Pizza", "ITA", LocalDate.of(2026, 11, 2), 4);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(
                List.of("Italy", "Japan"),
                List.copyOf(presenter.stats.getTopRatedCountries().keySet()));
    }

    @Test
    void countryMissingFromTheMappingUsesItsCode() {
        stamp("Mystery Stew", "ZZZ", LocalDate.of(2026, 11, 1), 3);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(1, presenter.stats.getCountriesTried());
        assertEquals(List.of("Mystery Stew"), presenter.stats.getDishesByCountry().get("ZZZ"));
        assertTrue(presenter.stats.getTopRatedCountries().containsKey("ZZZ"));
        for (int tried : presenter.stats.getTriedByRegion().values()) {
            assertEquals(0, tried);
        }
    }

    @Test
    void sameDishTwiceIsListedTwice() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 1), 5);
        stamp("Sushi", "JPN", LocalDate.of(2026, 11, 8), 4);

        interactor.execute(new ViewProfileInputData("arnab"));

        assertEquals(List.of("Sushi", "Sushi"), presenter.stats.getDishesByCountry().get("Japan"));
        assertEquals(1, presenter.stats.getCountriesTried());
    }
}
