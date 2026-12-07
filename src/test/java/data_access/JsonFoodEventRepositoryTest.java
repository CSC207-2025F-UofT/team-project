package data_access;

import entity.Building;
import entity.FoodEvent;
import entity.FoodType;
import entity.Location;
import entity.Subject;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Set;

import entity.Report;
import entity.ReportReason;

import java.io.IOException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;


public class JsonFoodEventRepositoryTest {

    @TempDir
    Path tempDir;

    private FoodEvent createTestEvent() {
        return new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building(
                                "ba",
                                "Bahen Centre",
                                43.6596,
                                -79.3977
                        ),
                        "2250"
                ),
                Set.of(FoodType.SNACK),
                Set.of(Subject.COMPUTER_SCIENCE),
                false,
                LocalDateTime.now(),
                LocalDateTime.now().plusHours(2)
        );
    }

    @Test
    void testSaveAndLoadFoodEvent() {
        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
                new JsonFoodEventRepository(filePath);

        FoodEvent event = createTestEvent();

        repository.save(event);

        assertTrue(Files.exists(filePath));

        JsonFoodEventRepository newRepository =
                new JsonFoodEventRepository(filePath);

        assertEquals(1, newRepository.getAllEvents().size());

        FoodEvent loadedEvent =
                newRepository.getFoodEventById("001");

        assertNotNull(loadedEvent);
        assertEquals(event.getTitle(), loadedEvent.getTitle());
        assertEquals(event.getCreatedAt(), loadedEvent.getCreatedAt());
        assertEquals(event.getExpiresAt(), loadedEvent.getExpiresAt());
    }
    @Test
    void testSaveAndLoadReport() {
        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
                new JsonFoodEventRepository(filePath);

        FoodEvent event = createTestEvent();
        repository.save(event);

        Report report = new Report(
                "report-001",
                "001",
                ReportReason.NO_LONGER_AVAILABLE,
                null,
                LocalDateTime.now()
        );

        repository.saveReport(report);

        JsonFoodEventRepository newRepository =
                new JsonFoodEventRepository(filePath);

        assertEquals(
                1,
                newRepository.getReportsForEvent("001").size()
        );

        Report loadedReport =
                newRepository.getReportsForEvent("001").get(0);

        assertEquals(report.getReportId(), loadedReport.getReportId());
        assertEquals(report.getEventId(), loadedReport.getEventId());
        assertEquals(report.getReason(), loadedReport.getReason());
        assertEquals(report.getCustomReason(), loadedReport.getCustomReason());
        assertEquals(report.getReportedAt(), loadedReport.getReportedAt());

        assertNotNull(newRepository.getFoodEventById("001"));
    }

    @Test
    void testRemoveExpiredEventAndReload() {
        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
                new JsonFoodEventRepository(filePath);

        FoodEvent event = createTestEvent();

        repository.save(event);

        assertEquals(1, repository.getAllActiveEvents().size());

        repository.removeFromActiveListings("001");

        assertEquals(0, repository.getAllActiveEvents().size());

        JsonFoodEventRepository newRepository =
                new JsonFoodEventRepository(filePath);

        assertEquals(0, newRepository.getAllActiveEvents().size());

        assertNull(newRepository.getFoodEventById("001"));
    }

    @Test
    void testNoTemporaryFilesRemainAfterSave() throws IOException {
        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
            new JsonFoodEventRepository(filePath);

        repository.save(createTestEvent());

        assertTrue(Files.exists(filePath));

        try (Stream<Path> files = Files.list(tempDir)) {
            assertEquals(1, files.count());
        }
    }

    @Test
    void testSaveFailsWhenParentDirectoryDoesNotExist() {
        Path filePath = tempDir
            .resolve("missing_directory")
            .resolve("food_data.json");

        JsonFoodEventRepository repository =
            new JsonFoodEventRepository(filePath);

        assertThrows(
            IllegalStateException.class,
            () -> repository.save(createTestEvent())
        );

        assertFalse(Files.exists(filePath));
    }
}