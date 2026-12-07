package integration;

import data_access.JsonFoodEventRepository;
import entity.Building;
import entity.FoodEvent;
import entity.FoodType;
import entity.Location;
import entity.ReportReason;
import entity.Subject;

import use_case.report_food_event.*;
import use_case.view_reports.*;
import use_case.expire_food_event.*;

import interface_adapter.report_food.ReportFoodEventPresenter;
import interface_adapter.report_food.ReportFoodEventViewModel;
import interface_adapter.view_reports.ViewReportsPresenter;
import interface_adapter.view_reports.ViewReportsViewModel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class FoodEventIntegrationTest {

    @TempDir
    Path tempDir;

    private FoodEvent createEvent(
            String eventId,
            LocalDateTime expiresAt) {

        return new FoodEvent(
                eventId,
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
                LocalDateTime.now().minusHours(3),
                expiresAt
        );
    }

    @Test
    void testReportAndViewReportsAfterReload() {

        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
                new JsonFoodEventRepository(filePath);

        FoodEvent event = createEvent(
                "event-001",
                LocalDateTime.now().plusHours(2)
        );

        repository.save(event);

        // Submit a report.
        ReportFoodEventViewModel reportViewModel =
                new ReportFoodEventViewModel();

        ReportFoodEventPresenter reportPresenter =
                new ReportFoodEventPresenter(reportViewModel);

        ReportFoodEventInteractor reportInteractor =
                new ReportFoodEventInteractor(
                        repository,
                        reportPresenter
                );

        reportInteractor.execute(
                new ReportFoodEventInputData(
                        "event-001",
                        ReportReason.OTHER,
                        "All pizza has been taken."
                )
        );

        assertTrue(reportViewModel.isSuccess());

        // Simulate restarting the application.
        JsonFoodEventRepository reloadedRepository =
                new JsonFoodEventRepository(filePath);

        // Retrieve the saved reports.
        ViewReportsViewModel viewReportsViewModel =
                new ViewReportsViewModel();

        ViewReportsPresenter viewReportsPresenter =
                new ViewReportsPresenter(viewReportsViewModel);

        ViewReportsInteractor viewReportsInteractor =
                new ViewReportsInteractor(
                        reloadedRepository,
                        viewReportsPresenter
                );

        viewReportsInteractor.execute(
                new ViewReportsInputData("event-001")
        );

        assertTrue(viewReportsViewModel.isReported());

        assertEquals(
                1,
                viewReportsViewModel.getReports().size()
        );

        assertTrue(
                viewReportsViewModel.getReports()
                        .get(0)
                        .contains("All pizza has been taken.")
        );

        // Verify that the original event remains unchanged.
        FoodEvent loadedEvent =
                reloadedRepository.getFoodEventById("event-001");

        assertNotNull(loadedEvent);
        assertEquals(event.getTitle(), loadedEvent.getTitle());
        assertEquals(event.getDescription(), loadedEvent.getDescription());
        assertEquals(event.getExpiresAt(), loadedEvent.getExpiresAt());
    }

    @Test
    void testExpireEventAndPersistRemoval() {

        Path filePath = tempDir.resolve("food_data.json");

        JsonFoodEventRepository repository =
                new JsonFoodEventRepository(filePath);

        FoodEvent expiredEvent = createEvent(
                "expired-001",
                LocalDateTime.now().minusMinutes(10)
        );

        FoodEvent activeEvent = createEvent(
                "active-001",
                LocalDateTime.now().plusHours(2)
        );

        repository.save(expiredEvent);
        repository.save(activeEvent);

        assertEquals(
                2,
                repository.getAllActiveEvents().size()
        );

        // Execute the actual expiration use case.
        ExpireFoodEventOutputBoundary presenter =
                outputData -> {};

        ExpireFoodEventInteractor expireInteractor =
                new ExpireFoodEventInteractor(
                        repository,
                        presenter
                );

        expireInteractor.execute(
                new ExpireFoodEventInputData()
        );

        assertNull(
                repository.getFoodEventById("expired-001")
        );

        assertNotNull(
                repository.getFoodEventById("active-001")
        );

        // Simulate restarting the application.
        JsonFoodEventRepository reloadedRepository =
                new JsonFoodEventRepository(filePath);

        assertEquals(
                1,
                reloadedRepository.getAllActiveEvents().size()
        );

        assertNull(
                reloadedRepository.getFoodEventById("expired-001")
        );

        assertNotNull(
                reloadedRepository.getFoodEventById("active-001")
        );
    }
}