package use_case.view_reports;

import entity.Report;

import java.util.List;

/**
 * Data access interface for retrieving reports of a food event.
 */
public interface ViewReportsDataAccessInterface {

  List<Report> getReportsForEvent(String eventId);
}