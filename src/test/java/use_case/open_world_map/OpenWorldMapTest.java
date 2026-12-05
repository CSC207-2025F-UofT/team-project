package use_case.open_world_map;

import static org.junit.jupiter.api.Assertions.*;

import data_access.FilePassportDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.FileWorldMapPassportReader;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import entities.User;
import entities.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.world_map.CountrySummary;
import interface_adapter.world_map.OpenWorldMapController;
import interface_adapter.world_map.OpenWorldMapPresenter;
import interface_adapter.world_map.WorldMapViewModel;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OpenWorldMapTest {
    @TempDir Path directory;
    private FileUserDataAccessObject users;
    private FilePassportDataAccessObject passports;
    private final WorldMapViewModel map = new WorldMapViewModel();
    private final ViewManagerModel navigation = new ViewManagerModel();
    private OpenWorldMapController controller;
    private static final LocalDate FIRST = LocalDate.of(2020, 3, 1);

    @BeforeEach
    void setUp() {
        users =
                new FileUserDataAccessObject(
                        directory.resolve("users.json").toString(), new UserFactory());
        users.save(new User("u1", "alice", "pw"));
        users.save(new User("u2", "bob", "pw"));
        users.setCurrentUsername("alice");
        passports = new FilePassportDataAccessObject(directory.resolve("passports").toString());
        controller = controllerFor(passports);
    }

    private OpenWorldMapController controllerFor(FilePassportDataAccessObject storage) {
        return new OpenWorldMapController(
                new OpenWorldMapInteractor(
                        new FileWorldMapPassportReader(users, storage),
                        new OpenWorldMapPresenter(map, navigation)));
    }

    private void saveStamp(String id, String country, LocalDate date, int rating) {
        Passport passport = passports.getPassport("u1");
        Dish dish = new Dish("dish-" + country, "Soup", country, null, null, "", false);
        passport.addStamp(
                new DishStamp(id, dish, date, PlaceType.RESTAURANT, rating, "Dinner", "Cafe"));
        passports.savePassport(passport);
    }

    @Test
    void groupsPersistedStampsByCountryAndCountsRepeatDishes() {
        saveStamp("1", "JPN", FIRST.plusDays(2), 4);
        saveStamp("2", "ITA", FIRST.minusDays(1), 1);
        saveStamp("3", "JPN", FIRST, 5);
        // Open with a fresh DAO so the test reads the saved JSON.
        controllerFor(new FilePassportDataAccessObject(directory.resolve("passports").toString()))
                .execute();

        assertEquals(WorldMapViewModel.VIEW_NAME, navigation.getCurrentViewName());
        CountrySummary japan = map.summaryFor("JPN");
        assertEquals(2, japan.getStampCount());
        assertEquals("4.50 / 5", japan.getAverageRating());
        assertEquals(FIRST.toString(), japan.getFirstTried());
        assertEquals(FIRST.plusDays(2).toString(), japan.getLastTried());
        // Stamps stay in the order they were recorded: stamp 1, then stamp 3.
        assertEquals(FIRST.plusDays(2).toString(), japan.getStamps().get(0).getDate());
        CountrySummary.StampLine second = japan.getStamps().get(1);
        assertEquals("Soup", second.getDishName());
        assertEquals(FIRST.toString(), second.getDate());
        assertEquals("Restaurant", second.getPlace());
        assertEquals("5/5", second.getRating());
        assertEquals("Dinner", second.getNotes());
        assertEquals("Cafe", second.getRestaurantName());
        assertEquals(1, map.summaryFor("ITA").getStampCount());
        assertUntried("FRA");
    }

    @Test
    void reopeningRefreshesStampsAndReplacesThePreviousAccountsSummary() {
        saveStamp("1", "JPN", FIRST, 3);
        controller.execute();
        CountrySummary previous = map.summaryFor("JPN");
        saveStamp("2", "JPN", FIRST, 5);
        controller.execute();
        assertEquals(1, previous.getStampCount());
        assertEquals(2, map.summaryFor("JPN").getStampCount());
        users.setCurrentUsername("bob");
        controller.execute();
        assertEquals(WorldMapViewModel.VIEW_NAME, navigation.getCurrentViewName());
        assertUntried("JPN");
    }

    @Test
    void missingSessionOrUnknownUserClearsTheMapAndReturnsToLogin() {
        saveStamp("1", "JPN", FIRST, 3);
        for (String invalidSession : new String[] {null, "missing-user"}) {
            users.setCurrentUsername("alice");
            controller.execute();
            assertEquals(1, map.summaryFor("JPN").getStampCount());
            users.setCurrentUsername(invalidSession);
            controller.execute();
            assertEquals(LoginViewModel.VIEW_NAME, navigation.getCurrentViewName());
            assertUntried("JPN");
        }
    }

    private void assertUntried(String code) {
        CountrySummary summary = map.summaryFor(code);
        assertEquals(0, summary.getStampCount());
        assertTrue(summary.getStamps().isEmpty());
        assertEquals("", summary.getAverageRating());
        assertEquals("", summary.getFirstTried());
        assertEquals("", summary.getLastTried());
    }
}
