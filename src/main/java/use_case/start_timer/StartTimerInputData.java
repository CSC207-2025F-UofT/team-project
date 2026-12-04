package use_case.start_timer;

/**
 * The input data for the Start Timer Use Case.
 */
public class StartTimerInputData {
  private final String sessionType;

  /**
   * Constructs a StartTimerInputData object with the specified session type.
   *
   * @param sessionType the type of session to start
   */
  public StartTimerInputData(String sessionType) {
    this.sessionType = sessionType;
  }

  /**
   * Returns the type of session to start.
   */
  public String getSessionType() {
    return sessionType;
  }
}
