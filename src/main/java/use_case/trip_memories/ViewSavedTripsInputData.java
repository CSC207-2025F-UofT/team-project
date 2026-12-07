package use_case.trip_memories;

public class ViewSavedTripsInputData {
  private final String userId;

  public ViewSavedTripsInputData(String userId) {
    this.userId = userId;
  }

  public String getUserId() {
    return userId;
  }
}
