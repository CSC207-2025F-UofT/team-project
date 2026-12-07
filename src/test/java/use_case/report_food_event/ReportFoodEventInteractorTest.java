package use_case.report_food_event;

import entity.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ReportFoodEventInteractorTest {

    private static class FakeDataAccess
            implements ReportFoodEventDataAccessInterface {

        private final FoodEvent event;
        private final List<Report> reports = new ArrayList<>();

        FakeDataAccess(FoodEvent event) {
            this.event = event;
        }

        @Override
        public FoodEvent getFoodEventById(String eventId) {
            if (event != null && event.getEventId().equals(eventId)) {
                return event;
            }
            return null;
        }

        @Override
        public void saveReport(Report report) {
            reports.add(report);
        }
    }

    private static class FakePresenter
            implements ReportFoodEventOutputBoundary {

        private ReportFoodEventOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                ReportFoodEventOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    private FoodEvent createFoodEvent() {
        return new FoodEvent(
                "001",
                "Free Pizza",
                "Pizza available at Bahen",
                new Location(
                        new Building("ba", "Bahen Centre",
                                43.6596, -79.3977),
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
    void testSuccessfulReport() {
        FakeDataAccess dataAccess =
                new FakeDataAccess(createFoodEvent());
        FakePresenter presenter = new FakePresenter();

        ReportFoodEventInteractor interactor =
                new ReportFoodEventInteractor(dataAccess, presenter);

        ReportFoodEventInputData inputData =
                new ReportFoodEventInputData(
                        "001",
                        ReportReason.NO_LONGER_AVAILABLE,
                        null
                );

        interactor.execute(inputData);

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);

        assertEquals(1, dataAccess.reports.size());
        assertEquals("001", dataAccess.reports.get(0).getEventId());
        assertEquals(
                ReportReason.NO_LONGER_AVAILABLE,
                dataAccess.reports.get(0).getReason()
        );
    }

    @Test
    void testFoodEventDoesNotExist() {
        FakeDataAccess dataAccess = new FakeDataAccess(null);
        FakePresenter presenter = new FakePresenter();

        ReportFoodEventInteractor interactor =
                new ReportFoodEventInteractor(dataAccess, presenter);

        ReportFoodEventInputData inputData =
                new ReportFoodEventInputData(
                        "999",
                        ReportReason.NO_LONGER_AVAILABLE,
                        null
                );

        interactor.execute(inputData);

        assertEquals(
                "Food Alert does not exist.",
                presenter.errorMessage
        );
        assertNull(presenter.successData);
        assertEquals(0, dataAccess.reports.size());
    }

    @Test
    void testNullReportReason() {
        FakeDataAccess dataAccess =
                new FakeDataAccess(createFoodEvent());
        FakePresenter presenter = new FakePresenter();

        ReportFoodEventInteractor interactor =
                new ReportFoodEventInteractor(dataAccess, presenter);

        ReportFoodEventInputData inputData =
                new ReportFoodEventInputData("001", null, null);

        interactor.execute(inputData);

        assertEquals(
                "Please select a report reason.",
                presenter.errorMessage
        );
        assertNull(presenter.successData);
        assertEquals(0, dataAccess.reports.size());
    }

    @Test
    void testOtherReasonWithoutCustomReason() {
        FakeDataAccess dataAccess =
                new FakeDataAccess(createFoodEvent());
        FakePresenter presenter = new FakePresenter();

        ReportFoodEventInteractor interactor =
                new ReportFoodEventInteractor(dataAccess, presenter);

        ReportFoodEventInputData inputData =
                new ReportFoodEventInputData(
                        "001",
                        ReportReason.OTHER,
                        null
                );

        interactor.execute(inputData);

        assertEquals(
                "Please provide a custom reason.",
                presenter.errorMessage
        );
        assertNull(presenter.successData);
        assertEquals(0, dataAccess.reports.size());
    }

    @Test
    void testOtherReasonWithBlankCustomReason() {
        FakeDataAccess dataAccess =
                new FakeDataAccess(createFoodEvent());
        FakePresenter presenter = new FakePresenter();

        ReportFoodEventInteractor interactor =
                new ReportFoodEventInteractor(dataAccess, presenter);

        ReportFoodEventInputData inputData =
                new ReportFoodEventInputData(
                        "001",
                        ReportReason.OTHER,
                        "   "
                );

        interactor.execute(inputData);

        assertEquals(
                "Please provide a custom reason.",
                presenter.errorMessage
        );
        assertNull(presenter.successData);
        assertEquals(0, dataAccess.reports.size());
    }
}
