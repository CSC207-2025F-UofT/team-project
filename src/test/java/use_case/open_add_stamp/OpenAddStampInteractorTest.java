package use_case.open_add_stamp;

import static org.junit.jupiter.api.Assertions.*;

import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import entities.User;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.stamp_dish.CountryListDataAccessInterface;

class OpenAddStampInteractorTest {

    /** Knows one user, "brian" (id u1), and who is logged in. */
    static class FakeUsers implements OpenAddStampUserDataAccessInterface {
        String currentUsername;
        final Map<String, User> users = new HashMap<>();

        @Override
        public String getCurrentUsername() {
            return currentUsername;
        }

        @Override
        public User get(String username) {
            return users.get(username);
        }
    }

    /** Stores passports in a map instead of a file. */
    static class FakePassports implements OpenAddStampPassportDataAccessInterface {
        final Map<String, Passport> passports = new HashMap<>();

        @Override
        public Passport getPassport(String userId) {
            return passports.computeIfAbsent(userId, Passport::new);
        }
    }

    /** Only knows two countries. */
    static class FakeCountryList implements CountryListDataAccessInterface {
        @Override
        public Map<String, String> getCountryNamesByCode() {
            return Map.of("THA", "Thailand", "ETH", "Ethiopia");
        }
    }

    /** Remembers what the interactor told it. */
    static class FakePresenter implements OpenAddStampOutputBoundary {
        OpenAddStampOutputData lastSuccess;
        boolean sentToLogin = false;

        @Override
        public void prepareSuccessView(OpenAddStampOutputData outputData) {
            lastSuccess = outputData;
        }

        @Override
        public void prepareNotLoggedInView() {
            sentToLogin = true;
        }
    }

    private FakeUsers users;
    private FakePassports passports;
    private FakePresenter presenter;
    private OpenAddStampInteractor interactor;

    @BeforeEach
    void setUp() {
        users = new FakeUsers();
        users.users.put("brian", new User("u1", "brian", "password"));
        passports = new FakePassports();
        presenter = new FakePresenter();
        interactor = new OpenAddStampInteractor(users, passports, new FakeCountryList(), presenter);
    }

    /** Adds a stamp from the given country to u1's passport. */
    private void addStamp(String stampId, String countryCode) {
        Dish dish = new Dish("d-" + stampId, "Some dish", countryCode, null, null, "", false);
        passports
                .getPassport("u1")
                .addStamp(
                        new DishStamp(
                                stampId,
                                dish,
                                LocalDate.of(2026, 11, 1),
                                PlaceType.HOME,
                                5,
                                "",
                                ""));
    }

    @Test
    void nobodyLoggedInGoesToLogin() {
        users.currentUsername = null;

        interactor.execute();

        assertTrue(presenter.sentToLogin);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void unknownUsernameGoesToLogin() {
        users.currentUsername = "ghost";

        interactor.execute();

        assertTrue(presenter.sentToLogin);
        assertNull(presenter.lastSuccess);
    }

    @Test
    void newUserGetsEmptyPassportTotals() {
        users.currentUsername = "brian";

        interactor.execute();

        assertFalse(presenter.sentToLogin);
        assertEquals("u1", presenter.lastSuccess.getUserId());
        assertEquals(0, presenter.lastSuccess.getTotalStamps());
        assertEquals(0, presenter.lastSuccess.getTotalCountries());
    }

    @Test
    void existingStampsAreCounted() {
        users.currentUsername = "brian";
        addStamp("s1", "THA");
        addStamp("s2", "THA");
        addStamp("s3", "ETH");

        interactor.execute();

        assertEquals(3, presenter.lastSuccess.getTotalStamps());
        assertEquals(2, presenter.lastSuccess.getTotalCountries());
    }

    @Test
    void countryListIsPassedThrough() {
        users.currentUsername = "brian";

        interactor.execute();

        assertEquals("Thailand", presenter.lastSuccess.getCountryNamesByCode().get("THA"));
        assertEquals(2, presenter.lastSuccess.getCountryNamesByCode().size());
    }
}
