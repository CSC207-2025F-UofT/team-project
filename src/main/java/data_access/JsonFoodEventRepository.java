package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import entity.FoodEvent;
import entity.Report;
import use_case.browse_food.FoodEventRepository;
import use_case.create_food.CreateFoodDataAccessInterface;
import use_case.expire_food_event.ExpireFoodEventDataAccessInterface;
import use_case.report_food_event.ReportFoodEventDataAccessInterface;
import use_case.view_reports.ViewReportsDataAccessInterface;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


/**
 * Repository for storing food events and reports
 * with JSON file persistence.
 */
public class JsonFoodEventRepository implements
    CreateFoodDataAccessInterface,
    FoodEventRepository,
    ReportFoodEventDataAccessInterface,
    ExpireFoodEventDataAccessInterface,
    ViewReportsDataAccessInterface {

  private final List<FoodEvent> foodEvents = new ArrayList<>();
  private final List<Report> reports = new ArrayList<>();

  private final Gson gson = new GsonBuilder()
      .registerTypeAdapter(
          LocalDateTime.class,
          new LocalDateTimeAdapter().nullSafe()
      )
      .setPrettyPrinting()
      .create();

  private final Path filePath;

  /**
   * Constructs a repository and loads existing data from the JSON file.
   *
   * @param filePath the path to the JSON storage file
   */

  public JsonFoodEventRepository(Path filePath) {
    this.filePath = filePath;
    loadFromFile();
  }

  @Override
  public void save(FoodEvent event) {
    foodEvents.add(event);
    saveToFile();
  }

  @Override
  public List<FoodEvent> getAllEvents() {
    return new ArrayList<>(foodEvents);
  }

  @Override
  public FoodEvent getFoodEventById(String eventId) {
    for (FoodEvent event : foodEvents) {
      if (event.getEventId().equals(eventId)) {
        return event;
      }
    }
    return null;
  }

  @Override
  public void saveReport(Report report) {
    reports.add(report);
    saveToFile();
  }

  @Override
  public List<Report> getReportsForEvent(String eventId) {
    List<Report> result = new ArrayList<>();

    for (Report report : reports) {
      if (report.getEventId().equals(eventId)) {
        result.add(report);
      }
    }

    return result;
  }

  @Override
  public List<FoodEvent> getAllActiveEvents() {
    return new ArrayList<>(foodEvents);
  }

  @Override
  public void removeFromActiveListings(String eventId) {
    boolean removed = foodEvents.removeIf(
        event -> event.getEventId().equals(eventId)
    );

    if (removed) {
      saveToFile();
    }
  }

  private static class StoredData {

    private List<FoodEvent> foodEvents;
    private List<Report> reports;

    StoredData(List<FoodEvent> foodEvents,
               List<Report> reports) {
      this.foodEvents = foodEvents;
      this.reports = reports;
    }
  }

  private void saveToFile() {
    StoredData data = new StoredData(foodEvents, reports);
    Path tempFile = null;

    try {
      Path target = filePath.toAbsolutePath();

      tempFile = Files.createTempFile(
          target.getParent(), "food_data_", ".tmp");

      try (Writer writer = Files.newBufferedWriter(tempFile)) {
        gson.toJson(data, writer);
      }

      Files.move(
          tempFile,
          target,
          StandardCopyOption.REPLACE_EXISTING,
          StandardCopyOption.ATOMIC_MOVE
      );

    } catch (IOException e) {
      throw new IllegalStateException(
          "Failed to save food event data.", e
      );
    } finally {
      if (tempFile != null) {
        try {
          Files.deleteIfExists(tempFile);
        } catch (IOException e) {
          // Temporary file cleanup failed.
        }
      }
    }
  }

  private void loadFromFile() {
    if (!Files.exists(filePath)) {
      return;
    }

    try (Reader reader = Files.newBufferedReader(filePath)) {
      StoredData data = gson.fromJson(
          reader, StoredData.class
      );

      if (data == null
          || data.foodEvents == null
          || data.reports == null) {
        throw new IllegalStateException(
            "Invalid food event data."
        );
      }

      foodEvents.clear();
      reports.clear();

      foodEvents.addAll(data.foodEvents);
      reports.addAll(data.reports);

    } catch (IOException e) {
      throw new IllegalStateException(
          "Failed to load food event data.", e
      );
    }
  }
}
