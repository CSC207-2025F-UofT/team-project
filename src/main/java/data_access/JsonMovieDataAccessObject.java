package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;
import entity.Movie;
import entity.Review;
import entity.Watchlist;
import use_case.recommendations.RatedMoviesDataAccessInterface;
import use_case.stats.StatsDataAccessInterface;
import use_case.watchlist.WatchlistDataAccessInterface;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JsonMovieDataAccessObject implements WatchlistDataAccessInterface, StatsDataAccessInterface, RatedMoviesDataAccessInterface {

    private final File jsonFile;
    private final Watchlist watchlist;
    private final Gson gson;

    public JsonMovieDataAccessObject(String filePath) {
        this.jsonFile = new File(filePath);
        this.watchlist = new Watchlist();
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (date, type, context) ->
                        new JsonPrimitive(date.format(DateTimeFormatter.ISO_LOCAL_DATE)))
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, context) ->
                        LocalDate.parse(json.getAsString(), DateTimeFormatter.ISO_LOCAL_DATE))
                .setPrettyPrinting()
                .create();

        if (jsonFile.exists() && jsonFile.length() > 0) {
            load();
        } else {
            createParentDirectories();
            save();
        }
    }

    private void createParentDirectories() {
        File parent = jsonFile.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
    }

    private void load() {
        try (FileReader reader = new FileReader(jsonFile)) {
            Type listType = new TypeToken<ArrayList<Review>>() {}.getType();
            List<Review> loadedReviews = gson.fromJson(reader, listType);
            if (loadedReviews != null) {
                for (Review review : loadedReviews) {
                    watchlist.addReview(review);
                }
            }
        } catch (IOException | JsonParseException e) {
            // If the file is missing or corrupted, start with an empty watchlist without crashing the application.
        }
    }

    private void save() {
        createParentDirectories();
        final File tempFile = new File(jsonFile.getAbsolutePath() + ".tmp");
        try {
            try (FileWriter writer = new FileWriter(tempFile)) {
                gson.toJson(watchlist.getReviews(), writer);
            }
            Files.move(tempFile.toPath(), jsonFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            // Atomic move failed or not supported; attempt standard replace
            try {
                Files.move(tempFile.toPath(), jsonFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new RuntimeException("Could not save watchlist data to file: " + jsonFile.getPath(), ex);
            }
        }
    }

    @Override
    public void saveReview(Review review) {
        watchlist.addReview(review);
        save();
    }

    @Override
    public void removeReview(int movieID) {
        watchlist.removeReview(movieID);
        save();
    }

    @Override
    public Review getReview(int movieID) {
        return watchlist.getReview(movieID);
    }

    @Override
    public List<Review> getAllReviews() {
        return new ArrayList<>(watchlist.getReviews());
    }

    @Override
    public boolean existsById(int movieID) {
        return watchlist.getReview(movieID) != null;
    }
}
