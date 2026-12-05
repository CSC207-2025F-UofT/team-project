package data_access;

import static org.junit.jupiter.api.Assertions.*;

import entities.BucketListItem;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Tests for FilePassportDataAccessObject: each user's passport is saved to its own JSON file and
 * loaded back. JSON file and loaded back. Each test uses its own temporary folder, so the real
 * data/passports folder is never touched.
 */
class FilePassportDataAccessObjectTest {

    /** Makes a path to a passports folder inside a fresh temporary folder (not created yet). */
    private static String newPassportsFolder() throws IOException {
        final Path folder = Files.createTempDirectory("food-passport-test");
        return folder.resolve("data").resolve("passports").toString();
    }

    private static Dish sushi() {
        return new Dish(
                "52771",
                "Sushi",
                "JPN",
                "Seafood",
                "https://example.com/sushi.jpg",
                "Roll the rice.",
                false);
    }

    @Test
    void userWithNoFileGetsEmptyPassport() throws IOException {
        final FilePassportDataAccessObject dao =
                new FilePassportDataAccessObject(newPassportsFolder());

        final Passport passport = dao.getPassport("user-1");

        assertEquals("user-1", passport.getUserId());
        assertTrue(passport.getStamps().isEmpty());
        assertTrue(passport.getBucketList().isEmpty());
    }

    @Test
    void savedStampIsLoadedBackWithEveryField() throws IOException {
        final String folder = newPassportsFolder();
        final Passport passport = new Passport("user-1");
        passport.addStamp(
                new DishStamp(
                        "stamp-1",
                        sushi(),
                        LocalDate.of(2026, 11, 1),
                        PlaceType.RESTAURANT,
                        5,
                        "Amazing",
                        "Sushi Kaji"));
        new FilePassportDataAccessObject(folder).savePassport(passport);

        // a new DAO has an empty cache, so this really reads the file
        final Passport loaded = new FilePassportDataAccessObject(folder).getPassport("user-1");

        assertEquals(1, loaded.getStamps().size());
        final DishStamp stamp = loaded.getStamps().get(0);
        assertEquals("stamp-1", stamp.getId());
        assertEquals(LocalDate.of(2026, 11, 1), stamp.getDate());
        assertEquals(PlaceType.RESTAURANT, stamp.getPlaceType());
        assertEquals(5, stamp.getRating());
        assertEquals("Amazing", stamp.getNotes());
        assertEquals("Sushi Kaji", stamp.getRestaurantName());

        final Dish dish = stamp.getDish();
        assertEquals("52771", dish.getId());
        assertEquals("Sushi", dish.getName());
        assertEquals("JPN", dish.getCountryCode());
        assertEquals("Seafood", dish.getCategory());
        assertEquals("https://example.com/sushi.jpg", dish.getThumbnailUrl());
        assertEquals("Roll the rice.", dish.getInstruction());
        assertFalse(dish.isManual());
    }

    @Test
    void missingOptionalFieldsStayNull() throws IOException {
        final String folder = newPassportsFolder();
        final Dish manualDish = new Dish(null, "Mum's curry", "IND", null, null, null, true);
        final Passport passport = new Passport("user-1");
        passport.addStamp(
                new DishStamp(
                        "stamp-1",
                        manualDish,
                        LocalDate.of(2026, 10, 5),
                        PlaceType.HOME,
                        4,
                        null,
                        null));
        new FilePassportDataAccessObject(folder).savePassport(passport);

        final DishStamp stamp =
                new FilePassportDataAccessObject(folder).getPassport("user-1").getStamps().get(0);

        assertNull(stamp.getNotes());
        assertNull(stamp.getRestaurantName());
        assertNull(stamp.getDish().getId());
        assertNull(stamp.getDish().getCategory());
        assertNull(stamp.getDish().getThumbnailUrl());
        assertNull(stamp.getDish().getInstruction());
        assertTrue(stamp.getDish().isManual());
    }

    @Test
    void bucketListItemIsLoadedBackWithCompletedFlag() throws IOException {
        final String folder = newPassportsFolder();
        final Passport passport = new Passport("user-1");
        final BucketListItem done = new BucketListItem("item-1", sushi(), LocalDate.of(2026, 9, 1));
        done.markCompleted();
        passport.addToBucketList(done);
        passport.addToBucketList(new BucketListItem("item-2", sushi(), LocalDate.of(2026, 9, 2)));
        new FilePassportDataAccessObject(folder).savePassport(passport);

        final Passport loaded = new FilePassportDataAccessObject(folder).getPassport("user-1");

        assertEquals(2, loaded.getBucketList().size());
        assertEquals("item-1", loaded.getBucketList().get(0).getId());
        assertEquals(LocalDate.of(2026, 9, 1), loaded.getBucketList().get(0).getAddedOn());
        assertTrue(loaded.getBucketList().get(0).isCompleted());
        assertFalse(loaded.getBucketList().get(1).isCompleted());
    }

    @Test
    void eachUserHasTheirOwnFile() throws IOException {
        final String folder = newPassportsFolder();
        final FilePassportDataAccessObject dao = new FilePassportDataAccessObject(folder);
        final Passport first = new Passport("user-1");
        first.addStamp(
                new DishStamp(
                        "stamp-1",
                        sushi(),
                        LocalDate.of(2026, 11, 1),
                        PlaceType.HOME,
                        3,
                        null,
                        null));
        dao.savePassport(first);
        dao.savePassport(new Passport("user-2"));

        final FilePassportDataAccessObject reloaded = new FilePassportDataAccessObject(folder);

        assertTrue(Files.exists(Path.of(folder, "user-1.json")));
        assertTrue(Files.exists(Path.of(folder, "user-2.json")));
        assertEquals(1, reloaded.getPassport("user-1").getStamps().size());
        assertTrue(reloaded.getPassport("user-2").getStamps().isEmpty());
    }

    @Test
    void deletePassportRemovesTheFile() throws IOException {
        final String folder = newPassportsFolder();
        final FilePassportDataAccessObject dao = new FilePassportDataAccessObject(folder);
        final Passport passport = new Passport("user-1");
        passport.addStamp(
                new DishStamp(
                        "stamp-1",
                        sushi(),
                        LocalDate.of(2026, 11, 1),
                        PlaceType.HOME,
                        3,
                        null,
                        null));
        dao.savePassport(passport);

        dao.deletePassport("user-1");

        assertFalse(Files.exists(Path.of(folder, "user-1.json")));
        assertTrue(dao.getPassport("user-1").getStamps().isEmpty());
        assertTrue(
                new FilePassportDataAccessObject(folder)
                        .getPassport("user-1")
                        .getStamps()
                        .isEmpty());
    }

    @Test
    void deletingPassportWithNoFileDoesNothing() throws IOException {
        final FilePassportDataAccessObject dao =
                new FilePassportDataAccessObject(newPassportsFolder());

        dao.deletePassport("user-without-stamps");

        assertTrue(dao.getPassport("user-without-stamps").getStamps().isEmpty());
    }
}
