package use_case.bucket_list;

import static org.junit.jupiter.api.Assertions.*;

import data_access.FilePassportDataAccessObject;
import entities.BucketListItem;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.DishData;

class BucketListInteractorTest implements BucketListOutputBoundary {
    private List<Boolean> savedStatuses;
    private List<BucketListEntry> items;

    @Override
    public void presentSavedStatuses(List<Boolean> saved) {
        savedStatuses = saved;
    }

    @Override
    public void presentItems(List<BucketListEntry> entries) {
        items = entries;
    }

    private boolean isSaved(BucketListInteractor interactor, String userId, DishData dish) {
        interactor.loadSavedStatuses(userId, List.of(dish));
        return savedStatuses.get(0);
    }

    private List<BucketListEntry> items(BucketListInteractor interactor, String userId) {
        interactor.loadItems(userId);
        return items;
    }

    @TempDir Path directory;

    private final DishData dish =
            new DishData(
                    new Dish(
                            "100",
                            "Soup",
                            "ITA",
                            "Starter",
                            "https://example.org/soup.jpg",
                            "Simmer gently.",
                            false));

    private BucketListInteractor open() {
        return new BucketListInteractor(
                new FilePassportDataAccessObject(directory.toString()), this);
    }

    @Test
    void saveAndRemoveSurviveRestartAndKeepOtherUsersAndStamps() {
        FilePassportDataAccessObject storage =
                new FilePassportDataAccessObject(directory.toString());
        Passport passport = storage.getPassport("andy");
        passport.addStamp(
                new DishStamp(
                        "stamp1",
                        dish.toDish(),
                        LocalDate.of(2025, 3, 4),
                        PlaceType.HOME,
                        5,
                        "Excellent",
                        null));
        storage.savePassport(passport);

        BucketListInteractor bucketList = new BucketListInteractor(storage, this);
        LocalDate beforeSave = LocalDate.now();
        bucketList.setSaved(new BucketListInputData("andy", dish, true));
        bucketList.setSaved(new BucketListInputData("andy", dish, true));

        BucketListInteractor restarted = open();
        assertTrue(isSaved(restarted, "andy", dish));
        assertFalse(isSaved(restarted, "brian", dish));
        assertEquals(1, items(restarted, "andy").size());
        BucketListEntry entry = items(restarted, "andy").get(0);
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
        assertTrue(items(open(), "andy").isEmpty());
        assertTrue(isSaved(open(), "brian", dish));
        Passport after = new FilePassportDataAccessObject(directory.toString()).getPassport("andy");
        assertEquals("stamp1", after.getStamps().get(0).getId());
    }

    @Test
    void distinctMealIdsAndOlderEntriesKeepTheirIdentityAndDate() {
        FilePassportDataAccessObject storage =
                new FilePassportDataAccessObject(directory.toString());
        Passport passport = storage.getPassport("andy");
        Dish legacy = new Dish(null, "Pasta", "ITA", null, null, "Boil water.", false);
        LocalDate originalDate = LocalDate.of(2024, 2, 1);
        passport.addToBucketList(new BucketListItem("old-item", legacy, originalDate));
        storage.savePassport(passport);
        BucketListInteractor bucketList = open();
        DishData refreshed = new DishData(new Dish("200", "Pasta", "ITA", null, null, null, false));
        bucketList.setSaved(new BucketListInputData("andy", refreshed, true));
        assertEquals(originalDate, items(bucketList, "andy").get(0).addedOn);
        assertTrue(isSaved(bucketList, "andy", refreshed));
        bucketList.setSaved(new BucketListInputData("andy", dish, true));
        DishData other =
                new DishData(new Dish("300", dish.name, dish.countryCode, null, null, null, false));
        assertFalse(isSaved(bucketList, "andy", other));
        assertEquals(2, items(bucketList, "andy").size());
    }

    @Test
    void failedSaveLeavesCachedMembershipUnchanged() throws IOException {
        Path unavailable = Files.createFile(directory.resolve("file-not-directory"));
        BucketListInteractor bucketList =
                new BucketListInteractor(
                        new FilePassportDataAccessObject(unavailable.toString()), this);
        assertThrows(
                UncheckedIOException.class,
                () -> bucketList.setSaved(new BucketListInputData("andy", dish, true)));
        assertFalse(isSaved(bucketList, "andy", dish));
    }
}
