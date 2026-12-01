package use_case.bucket_list;

import data_access.FilePassportDataAccessObject;
import entities.BucketListItem;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.DishData;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BucketListInteractorTest {
    @TempDir Path directory;

    private final DishData dish = new DishData(new Dish("100", "Soup", "ITA", "Starter",
            "https://example.org/soup.jpg", "Simmer gently.", false));

    private BucketListInteractor open() {
        return new BucketListInteractor(new FilePassportDataAccessObject(directory.toString()));
    }

    @Test
    void saveAndRemoveSurviveRestartAndKeepOtherUsersAndStamps() {
        FilePassportDataAccessObject storage = new FilePassportDataAccessObject(directory.toString());
        Passport passport = storage.getPassport("andy");
        passport.addStamp(new DishStamp("stamp1", dish.toDish(), LocalDate.of(2025, 3, 4),
                PlaceType.HOME, 5, "Excellent", null));
        storage.savePassport(passport);

        BucketListInteractor bucketList = new BucketListInteractor(storage);
        LocalDate beforeSave = LocalDate.now();
        bucketList.setSaved(new BucketListInputData("andy", dish, true));
        bucketList.setSaved(new BucketListInputData("andy", dish, true));

        BucketListInteractor restarted = open();
        assertTrue(restarted.isSaved("andy", dish));
        assertFalse(restarted.isSaved("brian", dish));
        assertEquals(1, restarted.getItems("andy").size());
        BucketListEntry entry = restarted.getItems("andy").get(0);
        assertFalse(entry.addedOn.isBefore(beforeSave));
        assertFalse(entry.addedOn.isAfter(LocalDate.now()));
        assertEquals(dish.name, entry.dish.name);
        assertEquals(dish.countryCode, entry.dish.countryCode);
        assertEquals(dish.imageUrl, entry.dish.imageUrl);
        assertEquals(dish.instruction, entry.dish.instruction);
        assertEquals(dish.id, entry.dish.id);
        assertEquals(dish.category, entry.dish.category);

        restarted.setSaved(new BucketListInputData("brian", dish, true));
        restarted.setSaved(new BucketListInputData("andy", dish, false));
        restarted.setSaved(new BucketListInputData("andy", dish, false));
        assertTrue(open().getItems("andy").isEmpty());
        assertTrue(open().isSaved("brian", dish));
        Passport after = new FilePassportDataAccessObject(directory.toString()).getPassport("andy");
        assertEquals("stamp1", after.getStamps().get(0).getId());
    }

    @Test
    void distinctMealIdsAndOlderEntriesKeepTheirIdentityAndDate() {
        FilePassportDataAccessObject storage = new FilePassportDataAccessObject(directory.toString());
        Passport passport = storage.getPassport("andy");
        Dish legacy = new Dish(null, "Pasta", "ITA", null, null, "Boil water.", false);
        LocalDate originalDate = LocalDate.of(2024, 2, 1);
        passport.addToBucketList(new BucketListItem("old-item", legacy, originalDate));
        storage.savePassport(passport);
        BucketListInteractor bucketList = open();
        DishData refreshed = new DishData(new Dish("200", "Pasta", "ITA", null, null, null, false));
        bucketList.setSaved(new BucketListInputData("andy", refreshed, true));
        assertEquals(originalDate, bucketList.getItems("andy").get(0).addedOn);
        assertTrue(bucketList.isSaved("andy", refreshed));
        bucketList.setSaved(new BucketListInputData("andy", dish, true));
        DishData other = new DishData(new Dish("300", dish.name, dish.countryCode, null, null, null, false));
        assertFalse(bucketList.isSaved("andy", other));
        assertEquals(2, bucketList.getItems("andy").size());
    }

    @Test
    void failedSaveLeavesCachedMembershipUnchanged() throws IOException {
        Path unavailable = Files.createFile(directory.resolve("file-not-directory"));
        BucketListInteractor bucketList = new BucketListInteractor(new FilePassportDataAccessObject(unavailable.toString()));
        assertThrows(UncheckedIOException.class, () -> bucketList.setSaved(new BucketListInputData("andy", dish, true)));
        assertFalse(bucketList.isSaved("andy", dish));
    }
}
