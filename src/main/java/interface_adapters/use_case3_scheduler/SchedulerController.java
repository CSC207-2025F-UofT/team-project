package interface_adapters.use_case3_scheduler;

// Turns the raw text from the form into SchedulerInputData and passes it onto the interactor
// via SchedulerInputBoundary. Text that cannot be read becomes null / -1, so the interactor's
// validate() rejects it and the error reaches the screen through the presenter like any other error.

import use_case.use_case3_scheduler.SchedulerInputBoundary;
import use_case.use_case3_scheduler.SchedulerInputData;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SchedulerController {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("H:mm"); // accepts 9:00 and 09:00
    private static final int INVALID = -1;

    private final SchedulerInputBoundary interactor;

    public SchedulerController(SchedulerInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void generateSchedule(String startDate, String numberOfDays, String dayStart,
                                 String dayEnd, String focusLength, String breakLength) {
        interactor.generateSchedule(new SchedulerInputData(
                parseDate(startDate), parseInt(numberOfDays),
                parseTime(dayStart), parseTime(dayEnd),
                parseInt(focusLength), parseInt(breakLength)));
    }

    // "2026-12-01" -> LocalDate, or null if it cannot be read
    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // "9:00" -> LocalTime, or null if it cannot be read
    static LocalTime parseTime(String text) {
        try {
            return LocalTime.parse(text.strip(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // "50" -> 50, or -1 if it is not a whole number
    static int parseInt(String text) {
        try {
            return Integer.parseInt(text.strip());
        } catch (NumberFormatException e) {
            return INVALID;
        }
    }
}