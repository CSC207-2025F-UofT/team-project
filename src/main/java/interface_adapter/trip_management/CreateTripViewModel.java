package interface_adapter.trip_management;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class CreateTripViewModel {

    private String tripId = "";
    private String destination = "";
    private String startDate = "";
    private String endDate = "";
    private String successMessage = "";
    private String error = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public String getTripId() {
        return tripId;
    }

    public void setTripId(String tripId) {
        this.tripId = tripId;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("trip", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}
