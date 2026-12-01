package use_case.log_expense;

/** A trip the user can switch to on the Log Expense screen. */
public final class LogExpenseTripOption {

  private final String id;
  private final String name;

  /**
   * Creates a trip option.
   *
   * @param id the trip id
   * @param name the trip's display name
   */
  public LogExpenseTripOption(String id, String name) {
    this.id = id;
    this.name = name;
  }

  /**
   * Returns the trip id.
   *
   * @return the trip id
   */
  public String getId() {
    return id;
  }

  /**
   * Returns the trip's display name.
   *
   * @return the trip name
   */
  public String getName() {
    return name;
  }
}
