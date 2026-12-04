package entities;

/**
 * A simple entity representing a study sessions. A session has a focus timer and a break timer.
 */
public class Session {
  private final int focusDuration;
  private final int breakDuration;

  /**
   * Constructs a Session with the specified focus and break durations.
   *
   * @param focusDuration the duration of the focus session in minutes
   * @param breakDuration the duration of the break session in minutes
   */
  public Session(int focusDuration, int breakDuration) {
    this.focusDuration = focusDuration;
    this.breakDuration = breakDuration;
  }

  public int getFocusDuration() {
    return this.focusDuration;
  }

  public int getBreakDuration() {
    return this.breakDuration;
  }

}