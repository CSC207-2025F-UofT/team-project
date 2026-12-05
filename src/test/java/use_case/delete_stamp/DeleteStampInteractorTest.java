package use_case.delete_stamp;

import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import entities.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Delete Stamp use case, with in-memory fakes for storage and the presenter.
 */
class DeleteStampInteractorTest {

    /** Fake user storage holding one user, "arnab". */
    private static class FakeUsers implements DeleteStampUserDataAccessInterface {
        @Override
        public User get(String username) {
            return "arnab".equals(username) ? new User("user-1", "arnab", "pw") : null;
        }
    }

    /** Fake passport storage that remembers how many times it saved. */
    private static class FakePassports implements DeleteStampDataAccessInterface {
        private final Map<String, Passport> passports = new HashMap<>();
        private int saves;

        @Override
        public Passport getPassport(String userId) {
            return passports.computeIfAbsent(userId, Passport::new);
        }

        @Override
        public void savePassport(Passport passport) {
            passports.put(passport.getUserId(), passport);
            saves++;
        }
    }

    /** Fake presenter that records what it was told. */
    private static class FakePresenter implements DeleteStampOutputBoundary {
        private DeleteStampOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(DeleteStampOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private final FakePassports passports = new FakePassports();
    private final FakePresenter presenter = new FakePresenter();
    private final DeleteStampInteractor interactor =
            new DeleteStampInteractor(new FakeUsers(), passports, presenter);
    private Passport passport;

    @BeforeEach
    void setUp() {
        passport = passports.getPassport("user-1");
        passport.addStamp(stamp("s1", "Sushi", "JPN"));
        passport.addStamp(stamp("s2", "Ramen", "JPN"));
        passport.addStamp(stamp("s3", "Biryani", "BGD"));
    }

    private static DishStamp stamp(String id, String dishName, String countryCode) {
        final Dish dish = new Dish(null, dishName, countryCode, null, null, null, true);
        return new DishStamp(id, dish, LocalDate.of(2026, 11, 1), PlaceType.HOME, 4, null, null);
    }

    @Test
    void deletingAStampRemovesItAndSaves() {
        interactor.execute(new DeleteStampInputData("arnab", "s2"));

        assertEquals("arnab", presenter.success.getUsername());
        assertEquals("Ramen", presenter.success.getDishName());
        assertNull(presenter.error);
        assertEquals(2, passport.getStamps().size());
        assertEquals(1, passports.saves);
    }

    @Test
    void deletingACountrysOnlyStampMeansItIsNoLongerTried() {
        interactor.execute(new DeleteStampInputData("arnab", "s3"));

        assertFalse(passport.hasTried("BGD"));
        assertTrue(passport.hasTried("JPN"));
    }

    @Test
    void unknownStampFailsAndSavesNothing() {
        interactor.execute(new DeleteStampInputData("arnab", "no-such-stamp"));

        assertEquals("That stamp no longer exists.", presenter.error);
        assertNull(presenter.success);
        assertEquals(3, passport.getStamps().size());
        assertEquals(0, passports.saves);
    }

    @Test
    void unknownUserFails() {
        interactor.execute(new DeleteStampInputData("ghost", "s1"));

        assertEquals("Could not find your account. Please log in again.", presenter.error);
        assertEquals(3, passport.getStamps().size());
        assertEquals(0, passports.saves);
    }
}
