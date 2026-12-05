package use_case.stamp_dish;

import static org.junit.jupiter.api.Assertions.*;

import entities.Passport;
import entities.PlaceType;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StampDishInteractorTest {

    /** Only knows two countries. */
    static class FakeCountryList implements CountryListDataAccessInterface {
        @Override
        public Map<String, String> getCountryNamesByCode() {
            return Map.of("THA", "Thailand", "ETH", "Ethiopia");
        }
    }

    /** Stores passports in a map instead of a file. */
    static class FakePassportDataAccess implements StampDishDataAccessInterface {
        final Map<String, Passport> passports = new HashMap<>();

        @Override
        public Passport getPassport(String userId) {
            return passports.computeIfAbsent(userId, Passport::new);
        }

        @Override
        public void savePassport(Passport passport) {
            passports.put(passport.getUserId(), passport);
        }
    }

    /** Remembers what the interactor told it. */
    static class FakePresenter implements StampDishOutputBoundary {
        StampDishOutputData lastSuccess;
        String lastError;

        @Override
        public void prepareSuccessView(StampDishOutputData outputData) {
            lastSuccess = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            lastError = errorMessage;
        }
    }

    private FakePassportDataAccess dataAccess;
    private FakePresenter presenter;
    private StampDishInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAccess = new FakePassportDataAccess();
        presenter = new FakePresenter();
        interactor = new StampDishInteractor(dataAccess, new FakeCountryList(), presenter);
    }

    /** Builds an input with sensible defaults, so each test only changes what it cares about. */
    private StampDishInputData input(
            String dishId, String dishName, String country, String date, int rating) {
        return new StampDishInputData(
                "demo-user",
                dishId,
                dishName,
                country,
                null,
                null,
                date,
                PlaceType.HOME,
                rating,
                "",
                "");
    }

    @Test
    void firstStampFromCountryIsNew() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 5));

        assertNull(presenter.lastError);
        assertTrue(presenter.lastSuccess.isNewCountry());
        assertEquals(1, presenter.lastSuccess.getTotalStamps());
        assertEquals("Thailand", presenter.lastSuccess.getCountry());
    }

    @Test
    void secondStampSameCountryIsNotNew() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 5));
        interactor.execute(input("52774", "Pad See Ew", "THA", "2026-11-02", 4));

        assertFalse(presenter.lastSuccess.isNewCountry());
        assertEquals(2, presenter.lastSuccess.getTotalStamps());
        assertEquals(1, presenter.lastSuccess.getTotalCountries());
    }

    @Test
    void twoCountriesCounted() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 5));
        interactor.execute(input(null, "Injera", "ETH", "2026-11-02", 4));

        assertTrue(presenter.lastSuccess.isNewCountry());
        assertEquals(2, presenter.lastSuccess.getTotalCountries());
    }

    @Test
    void futureDateFails() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2099-01-01", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void badDateTextFails() {
        interactor.execute(input("53191", "Pad Thai", "THA", "nov 3", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void ratingTooLowFails() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 0));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void ratingTooHighFails() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 6));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void unknownCountryFails() {
        interactor.execute(input(null, "Turkish Delight", "Narnia", "2026-11-01", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void nullCountryFails() {
        interactor.execute(input(null, "Mystery Dish", null, "2026-11-01", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void blankDishNameFails() {
        interactor.execute(input(null, "   ", "THA", "2026-11-01", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void failedStampIsNotSaved() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 0));

        assertEquals(0, dataAccess.getPassport("demo-user").getStamps().size());
    }

    @Test
    void manualDishGetsGeneratedId() {
        interactor.execute(input(null, "Injera", "ETH", "2026-11-01", 4));

        var stamp = dataAccess.getPassport("demo-user").getStamps().get(0);
        assertTrue(stamp.getDish().isManual());
        assertTrue(stamp.getDish().getId().startsWith("manual-"));
    }

    @Test
    void searchedDishKeepsItsId() {
        interactor.execute(input("53191", "Pad Thai", "THA", "2026-11-01", 5));

        var stamp = dataAccess.getPassport("demo-user").getStamps().get(0);
        assertFalse(stamp.getDish().isManual());
        assertEquals("53191", stamp.getDish().getId());
    }

    /** An interactor whose "today" is always 2026-12-04. */
    private StampDishInteractor interactorOn20261204() {
        Clock fixed = Clock.fixed(Instant.parse("2026-12-04T12:00:00Z"), ZoneOffset.UTC);
        return new StampDishInteractor(dataAccess, new FakeCountryList(), presenter, fixed);
    }

    @Test
    void todayIsAllowed() {
        interactorOn20261204().execute(input("53191", "Pad Thai", "THA", "2026-12-04", 5));

        assertNull(presenter.lastError);
        assertNotNull(presenter.lastSuccess);
    }

    @Test
    void tomorrowIsRejected() {
        interactorOn20261204().execute(input("53191", "Pad Thai", "THA", "2026-12-05", 5));

        assertNotNull(presenter.lastError);
        assertNull(presenter.lastSuccess);
    }
}
