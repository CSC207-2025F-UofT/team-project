package use_case.view_reports;

import entity.Report;
import entity.ReportReason;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class ViewReportsInteractorTest {

  @Test
  void testRetrieveReportsForSelectedEvent() {

    Report report1 = new Report(
        "report-001",
        "event-001",
        ReportReason.NO_LONGER_AVAILABLE,
        null,
        LocalDateTime.now()
    );

    Report report2 = new Report(
        "report-002",
        "event-002",
        ReportReason.INCORRECT_FOOD_INFORMATION,
        null,
        LocalDateTime.now()
    );

    Report report3 = new Report(
        "report-003",
        "event-001",
        ReportReason.OTHER,
        "All food has been taken.",
        LocalDateTime.now()
    );

    List<Report> storedReports =
        List.of(report1, report2, report3);

    ViewReportsDataAccessInterface dataAccess =
        eventId -> storedReports.stream()
            .filter(report ->
                report.getEventId().equals(eventId))
            .collect(Collectors.toList());

    ViewReportsOutputBoundary presenter = outputData -> {

      assertEquals(2, outputData.getReports().size());

      assertTrue(outputData.getReports().contains(report1));
      assertTrue(outputData.getReports().contains(report3));

      assertFalse(outputData.getReports().contains(report2));
    };

    ViewReportsInteractor interactor =
        new ViewReportsInteractor(dataAccess, presenter);

    interactor.execute(
        new ViewReportsInputData("event-001")
    );
  }

  @Test
  void testNoReportsForSelectedEvent() {

    ViewReportsDataAccessInterface dataAccess =
        eventId -> List.of();

    ViewReportsOutputBoundary presenter = outputData -> {
      assertNotNull(outputData.getReports());
      assertTrue(outputData.getReports().isEmpty());
    };

    ViewReportsInteractor interactor =
        new ViewReportsInteractor(dataAccess, presenter);

    interactor.execute(
        new ViewReportsInputData("event-003")
    );
  }

  @Test
  void testCorrectEventIdPassedToRepository() {

    boolean[] repositoryCalled = {false};
    boolean[] presenterCalled = {false};

    ViewReportsDataAccessInterface dataAccess = eventId -> {
      assertEquals("event-001", eventId);
      repositoryCalled[0] = true;
      return List.of();
    };

    ViewReportsOutputBoundary presenter = outputData -> {
      presenterCalled[0] = true;
    };

    ViewReportsInteractor interactor =
        new ViewReportsInteractor(dataAccess, presenter);

    interactor.execute(
        new ViewReportsInputData("event-001")
    );

    assertTrue(repositoryCalled[0]);
    assertTrue(presenterCalled[0]);
  }
}