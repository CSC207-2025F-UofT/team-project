package usecase.schedulersettings;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * The six values on the schedule generator form, saved so they are still there the next time the
 * app opens.
 *
 * <p>A field is null when it has no usable value, for example when the student typed "abc" into
 * Number of days.
 */
public class SchedulerSettings {
  private final LocalDate startDate;
  private final Integer numberOfDays;
  private final LocalTime dayStart;
  private final LocalTime dayEnd;
  private final Integer focusLength; // max minutes per focus block
  private final Integer breakLength; // minutes between blocks

  /**
   * Creates the settings. Any value may be null.
   *
   * @param startDate first day to schedule
   * @param numberOfDays how many days to schedule
   * @param dayStart when each day begins
   * @param dayEnd when each day ends
   * @param focusLength the longest a focus block may be, in minutes
   * @param breakLength the break between blocks, in minutes
   */
  public SchedulerSettings(
      LocalDate startDate,
      Integer numberOfDays,
      LocalTime dayStart,
      LocalTime dayEnd,
      Integer focusLength,
      Integer breakLength) {
    this.startDate = startDate;
    this.numberOfDays = numberOfDays;
    this.dayStart = dayStart;
    this.dayEnd = dayEnd;
    this.focusLength = focusLength;
    this.breakLength = breakLength;
  }

  // getters
  public LocalDate getStartDate() {
    return startDate;
  }

  public Integer getNumberOfDays() {
    return numberOfDays;
  }

  public LocalTime getDayStart() {
    return dayStart;
  }

  public LocalTime getDayEnd() {
    return dayEnd;
  }

  public Integer getFocusLength() {
    return focusLength;
  }

  public Integer getBreakLength() {
    return breakLength;
  }
}
