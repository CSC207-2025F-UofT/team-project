package interfaceadapters.scheduler;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import usecase.scheduler.SchedulerInputBoundary;
import usecase.scheduler.SchedulerInputData;

/**
 * Turns the raw text from the generator form into SchedulerInputData and passes it to the
 * interactor through SchedulerInputBoundary.
 *
 * <p>Text that cannot be read becomes null or -1, so the interactor's validation rejects it and the
 * error reaches the screen through the presenter like any other error.
 */
public class SchedulerController {

  private static final DateTimeFormatter TIME_FORMAT =
      DateTimeFormatter.ofPattern("H:mm"); // accepts 9:00 and 09:00
  private static final int INVALID = -1;

  private final SchedulerInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public SchedulerController(SchedulerInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Generates a schedule from the form's text fields.
   *
   * @param startDate first day, e.g. "2026-12-01"
   * @param numberOfDays how many days, e.g. "7"
   * @param dayStart when each day begins, e.g. "9:00" or "09:00"
   * @param dayEnd when each day ends, e.g. "21:00"
   * @param focusLength the longest focus block in minutes, e.g. "50"
   * @param breakLength the break between blocks in minutes, e.g. "10"
   */
  public void generateSchedule(
      String startDate,
      String numberOfDays,
      String dayStart,
      String dayEnd,
      String focusLength,
      String breakLength) {
    interactor.generateSchedule(
        new SchedulerInputData(
            parseDate(startDate), parseInt(numberOfDays),
            parseTime(dayStart), parseTime(dayEnd),
            parseInt(focusLength), parseInt(breakLength)));
  }

  /**
   * Reads a date such as "2026-12-01".
   *
   * @return the date, or null if the text cannot be read
   */
  static LocalDate parseDate(String text) {
    try {
      return LocalDate.parse(text.strip());
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /**
   * Reads a time such as "9:00".
   *
   * @return the time, or null if the text cannot be read
   */
  static LocalTime parseTime(String text) {
    try {
      return LocalTime.parse(text.strip(), TIME_FORMAT);
    } catch (DateTimeParseException e) {
      return null;
    }
  }

  /**
   * Reads a whole number such as "50".
   *
   * @return the number, or -1 if the text is not a whole number
   */
  static int parseInt(String text) {
    try {
      return Integer.parseInt(text.strip());
    } catch (NumberFormatException e) {
      return INVALID;
    }
  }
}
