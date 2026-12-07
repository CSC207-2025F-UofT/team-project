package usecase.importcalendar;

public interface ImportCalendarInputBoundary {
  void importCalendar(ImportCalendarInputData input);

  void clearCalendar();

  void logout(ImportSourceType sourceType);

  void loadEvents();
}
