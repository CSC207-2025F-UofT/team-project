package usecase.importcalendar;

public interface ImportCalendarOutputBoundary {
  void prepareSuccessView(ImportCalendarOutputData outputData);

  void prepareFailView(String errorMessage);
}
