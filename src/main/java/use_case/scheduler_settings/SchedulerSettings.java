package use_case.scheduler_settings;

import java.time.LocalDate;
import java.time.LocalTime;

// The six values on the schedule generator form, kept so they are still there the next time the app opens.
// A field is null when it has no usable value (e.g. the student typed "abc" into Number of days).

public class SchedulerSettings {
    private final LocalDate startDate;
    private final Integer numberOfDays;
    private final LocalTime dayStart;
    private final LocalTime dayEnd;
    private final Integer focusLength;  // max minutes per focus block
    private final Integer breakLength;  // minutes between blocks

    public SchedulerSettings(LocalDate startDate, Integer numberOfDays, LocalTime dayStart,
                             LocalTime dayEnd, Integer focusLength, Integer breakLength) {
        this.startDate = startDate;
        this.numberOfDays = numberOfDays;
        this.dayStart = dayStart;
        this.dayEnd = dayEnd;
        this.focusLength = focusLength;
        this.breakLength = breakLength;
    }

    // getters
    public LocalDate getStartDate() { return startDate; }
    public Integer getNumberOfDays() { return numberOfDays; }
    public LocalTime getDayStart() { return dayStart; }
    public LocalTime getDayEnd() { return dayEnd; }
    public Integer getFocusLength() { return focusLength; }
    public Integer getBreakLength() { return breakLength; }
}
