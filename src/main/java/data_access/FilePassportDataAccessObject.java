package data_access;

import entities.BucketListItem;
import entities.Dish;
import entities.DishStamp;
import entities.Passport;
import entities.PlaceType;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.bucket_list.BucketListDataAccessInterface;
import use_case.delete_account.DeleteAccountPassportDataAccessInterface;
import use_case.delete_stamp.DeleteStampDataAccessInterface;
import use_case.export_stats.ExportStatsPassportDataAccessInterface;
import use_case.open_add_stamp.OpenAddStampPassportDataAccessInterface;
import use_case.open_profile.OpenProfileDataAccessInterface;
import use_case.open_world_map.WorldMapUserPassportDataAccessInterface;
import use_case.stamp_dish.StampDishDataAccessInterface;

/**
 * DAO for passports, saving each user's passport as its own JSON file: {folder}/{userId}.json. A
 * user with no file yet gets an empty passport.
 */
public class FilePassportDataAccessObject
        implements BucketListDataAccessInterface,
                StampDishDataAccessInterface,
                DeleteAccountPassportDataAccessInterface,
                OpenProfileDataAccessInterface,
                ExportStatsPassportDataAccessInterface,
                OpenAddStampPassportDataAccessInterface,
                DeleteStampDataAccessInterface,
                WorldMapUserPassportDataAccessInterface {

    private final File folder;
    private final Map<String, Passport> cache = new HashMap<>();

    /**
     * Creates the data access object.
     *
     * @param folderPath the folder that holds the passport files, e.g. "data/passports"
     */
    public FilePassportDataAccessObject(String folderPath) {
        this.folder = new File(folderPath);
    }

    @Override
    public Passport getPassport(String userId) {
        if (!cache.containsKey(userId)) {
            final File file = fileFor(userId);
            final Passport passport = file.exists() ? load(file, userId) : new Passport(userId);
            cache.put(userId, passport);
        }
        return cache.get(userId);
    }

    @Override
    public void savePassport(Passport passport) {
        Path destination = fileFor(passport.getUserId()).toPath();
        try {
            Files.createDirectories(folder.toPath());
            Path temp = Files.createTempFile(folder.toPath(), ".passport-", ".tmp");
            try {
                Files.writeString(temp, toJson(passport).toString(2), StandardCharsets.UTF_8);
                try {
                    Files.move(
                            temp,
                            destination,
                            StandardCopyOption.ATOMIC_MOVE,
                            StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException ex) {
                    Files.move(temp, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
            cache.put(passport.getUserId(), passport);
        } catch (IOException ex) {
            throw new UncheckedIOException("Could not save passport", ex);
        }
    }

    /**
     * Deletes a user's passport file (used when an account is deleted).
     *
     * @param userId the user whose passport to delete
     */
    @Override
    public void deletePassport(String userId) {
        cache.remove(userId);
        try {
            Files.deleteIfExists(fileFor(userId).toPath());
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private File fileFor(String userId) {
        return new File(folder, userId + ".json");
    }

    // ---------- Reading ----------

    private Passport load(File file, String userId) {
        try {
            final JSONObject json =
                    new JSONObject(Files.readString(file.toPath(), StandardCharsets.UTF_8));
            final Passport passport = new Passport(userId);

            final JSONArray stamps = json.optJSONArray("stamps");
            for (int i = 0; stamps != null && i < stamps.length(); i++) {
                passport.addStamp(stampFromJson(stamps.getJSONObject(i)));
            }

            final JSONArray bucketList = json.optJSONArray("bucketList");
            for (int i = 0; bucketList != null && i < bucketList.length(); i++) {
                passport.addToBucketList(bucketItemFromJson(bucketList.getJSONObject(i)));
            }
            return passport;
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    private static DishStamp stampFromJson(JSONObject json) {
        return new DishStamp(
                json.getString("id"),
                dishFromJson(json.getJSONObject("dish")),
                LocalDate.parse(json.getString("date")),
                PlaceType.valueOf(json.getString("placeType")),
                json.getInt("rating"),
                json.optString("notes", null),
                json.optString("restaurantName", null));
    }

    /**
     * Restores a saved dish, including its original save date and completion flag.
     *
     * @param json stored JSON representation
     * @return the restored bucket-list item
     */
    private static BucketListItem bucketItemFromJson(JSONObject json) {
        final BucketListItem item =
                new BucketListItem(
                        json.getString("id"),
                        dishFromJson(json.getJSONObject("dish")),
                        LocalDate.parse(json.getString("addedOn")));
        if (json.optBoolean("completed", false)) {
            item.markCompleted();
        }
        return item;
    }

    private static Dish dishFromJson(JSONObject json) {
        return new Dish(
                json.optString("id", null),
                json.getString("name"),
                json.getString("countryCode"),
                json.optString("category", null),
                json.optString("thumbnailUrl", null),
                json.optString("instruction", null),
                json.optBoolean("isManual", false));
    }

    // ---------- Writing ----------

    private static JSONObject toJson(Passport passport) {
        final JSONArray stamps = new JSONArray();
        for (DishStamp stamp : passport.getStamps()) {
            stamps.put(
                    new JSONObject()
                            .put("id", stamp.getId())
                            .put("dish", dishToJson(stamp.getDish()))
                            .put("date", stamp.getDate().toString())
                            .put("placeType", stamp.getPlaceType().name())
                            .put("rating", stamp.getRating())
                            .put("notes", stamp.getNotes())
                            .put("restaurantName", stamp.getRestaurantName()));
        }

        final JSONArray bucketList = new JSONArray();
        for (BucketListItem item : passport.getBucketList()) {
            bucketList.put(
                    new JSONObject()
                            .put("id", item.getId())
                            .put("dish", dishToJson(item.getDish()))
                            .put("addedOn", item.getAddedOn().toString())
                            .put("completed", item.isCompleted()));
        }

        return new JSONObject()
                .put("userId", passport.getUserId())
                .put("stamps", stamps)
                .put("bucketList", bucketList);
    }

    private static JSONObject dishToJson(Dish dish) {
        return new JSONObject()
                .put("id", dish.getId())
                .put("name", dish.getName())
                .put("countryCode", dish.getCountryCode())
                .put("category", dish.getCategory())
                .put("thumbnailUrl", dish.getThumbnailUrl())
                .put("instruction", dish.getInstruction())
                .put("isManual", dish.isManual());
    }
}
