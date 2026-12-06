package interface_adapter.trip_management;

import entity.Trip;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetTripsViewModel {

    private List<Trip> trips = new ArrayList<>();
    private String error = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public List<Trip> getTrips() {
        return Collections.unmodifiableList(trips);
    }

    public void setTrips(List<Trip> trips) {
        this.trips = new ArrayList<>(trips);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("trips", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
