package use_case.open_profile;

import static org.junit.jupiter.api.Assertions.*;

import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests for the stats card extras in ProfileStats: the stamp total and the latest new country. */
class ProfileStatsTest {

    private static final Map<String, String> NAMES =
            Map.of("JPN", "Japan", "ITA", "Italy", "MAR", "Morocco");
    private static final Map<String, String> REGIONS =
            Map.of("JPN", "Asia", "ITA", "Europe", "MAR", "Africa");

    private final Passport passport = new Passport("user-1");

    private void stamp(String dishName, String countryCode, LocalDate date) {
        stamp(dishName, countryCode, date, 4);
    }

    private void stamp(String dishName, String countryCode, LocalDate date, int rating) {
        final Dish dish = new Dish(null, dishName, countryCode, null, null, null, true);
        passport.addStamp(
                new DishStamp(dishName + date, dish, date, PlaceType.HOME, rating, null, null));
    }

    private OpenProfileOutputData stats() {
        return ProfileStats.compute("arnab", passport, NAMES, REGIONS);
    }

    @Test
    void noStampsMeansNoLatestNewCountry() {
        assertEquals(0, stats().getTotalStamps());
        assertNull(stats().getLatestNewCountry());
        assertNull(stats().getLatestNewCountryDish());
    }

    @Test
    void totalStampsCountsEveryStamp() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 10, 1));
        stamp("Ramen", "JPN", LocalDate.of(2026, 10, 2));
        stamp("Pizza", "ITA", LocalDate.of(2026, 11, 1));

        assertEquals(3, stats().getTotalStamps());
    }

    @Test
    void latestNewCountryIsTheMostRecentlyTriedCountry() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 9, 1));
        stamp("Lamb Tagine", "MAR", LocalDate.of(2026, 11, 20));
        stamp("Pizza", "ITA", LocalDate.of(2026, 10, 5));

        assertEquals("Morocco", stats().getLatestNewCountry());
        assertEquals("Lamb Tagine", stats().getLatestNewCountryDish());
    }

    @Test
    void anotherDishFromAnOldCountryDoesNotMakeItNew() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 9, 1));
        stamp("Pizza", "ITA", LocalDate.of(2026, 10, 5));
        stamp("Ramen", "JPN", LocalDate.of(2026, 11, 30));

        assertEquals("Italy", stats().getLatestNewCountry());
        assertEquals("Pizza", stats().getLatestNewCountryDish());
    }

    @Test
    void theFirstDishFromThatCountryIsShown() {
        stamp("Couscous", "MAR", LocalDate.of(2026, 11, 25));
        stamp("Lamb Tagine", "MAR", LocalDate.of(2026, 11, 20));

        assertEquals("Lamb Tagine", stats().getLatestNewCountryDish());
    }

    @Test
    void ratingsRankEveryCountryNotJustTheTopThree() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 9, 1), 5);
        stamp("Ramen", "JPN", LocalDate.of(2026, 9, 2), 4);
        stamp("Pizza", "ITA", LocalDate.of(2026, 10, 5), 3);
        stamp("Lamb Tagine", "MAR", LocalDate.of(2026, 11, 20), 5);
        stamp("Crepes", "FRA", LocalDate.of(2026, 11, 21), 2);

        final Map<String, Double> ratings = stats().getTopRatedCountries();

        assertEquals(List.of("Morocco", "Japan", "Italy", "FRA"), List.copyOf(ratings.keySet()));
        assertEquals(4.5, ratings.get("Japan"), 0.001);
    }

    @Test
    void stampCountPerCountryComesFromTheDishTree() {
        stamp("Sushi", "JPN", LocalDate.of(2026, 9, 1), 5);
        stamp("Ramen", "JPN", LocalDate.of(2026, 9, 2), 4);
        stamp("Lamb Tagine", "MAR", LocalDate.of(2026, 11, 20), 5);

        for (String country : stats().getTopRatedCountries().keySet()) {
            assertTrue(stats().getDishesByCountry().containsKey(country));
        }
        assertEquals(2, stats().getDishesByCountry().get("Japan").size());
        assertEquals(1, stats().getDishesByCountry().get("Morocco").size());
    }

    @Test
    void stampsAreListedPerCountryOldestFirstWithTheirDetails() {
        final Dish ramen = new Dish(null, "Ramen", "JPN", null, null, null, true);
        passport.addStamp(
                new DishStamp(
                        "s2",
                        ramen,
                        LocalDate.of(2026, 11, 2),
                        PlaceType.RESTAURANT,
                        4,
                        "Spicy miso",
                        "Kinton Ramen"));
        stamp("Sushi", "JPN", LocalDate.of(2026, 9, 1), 5);
        stamp("Pizza", "ITA", LocalDate.of(2026, 10, 5), 3);

        final Map<String, List<StampSummary>> stamps = stats().getStampsByCountry();

        assertEquals(List.of("Italy", "Japan"), List.copyOf(stamps.keySet()));
        assertEquals("Sushi", stamps.get("Japan").get(0).getDishName());
        final StampSummary ramenStamp = stamps.get("Japan").get(1);
        assertEquals("s2", ramenStamp.getStampId());
        assertEquals(LocalDate.of(2026, 11, 2), ramenStamp.getDate());
        assertEquals("RESTAURANT", ramenStamp.getPlace());
        assertEquals("Kinton Ramen", ramenStamp.getRestaurantName());
        assertEquals(4, ramenStamp.getRating());
        assertEquals("Spicy miso", ramenStamp.getNotes());
    }
}
