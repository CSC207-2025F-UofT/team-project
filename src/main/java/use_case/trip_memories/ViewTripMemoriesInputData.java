package use_case.trip_memories;

public class ViewTripMemoriesInputData {
  private final String userId;
  private final String tripId;

  public ViewTripMemoriesInputData(
      String userId, String tripId) {
    this.userId = userId;
    this.tripId = tripId;
  }

  public String getUserId() {
    return userId;
  }

  public String getTripId() {
    return tripId;
  }
}
