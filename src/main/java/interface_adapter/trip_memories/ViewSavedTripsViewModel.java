package interface_adapter.trip_memories;

import entity.Trip;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

public class ViewSavedTripsViewModel {
  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  private List<Trip> upcomingTrips = new ArrayList<>();
  private List<Trip> pastTrips = new ArrayList<>();
  private String error = "";

  public List<Trip> getUpcomingTrips() {
    return new ArrayList<>(upcomingTrips);
  }

  public List<Trip> getPastTrips() {
    return new ArrayList<>(pastTrips);
  }

  public String getError() {
    return error;
  }

  public void setTrips(
      List<Trip> upcomingTrips,
      List<Trip> pastTrips) {

    this.upcomingTrips = new ArrayList<>(upcomingTrips);
    this.pastTrips = new ArrayList<>(pastTrips);
    this.error = "";
    firePropertyChanged();
  }

  public void setError(String error) {
    this.error = error;
    this.upcomingTrips = new ArrayList<>();
    this.pastTrips = new ArrayList<>();
    firePropertyChanged();
  }

  public void addPropertyChangeListener(
      PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }

  public void firePropertyChanged() {
    support.firePropertyChange("savedTrips", null, this);
  }
}
