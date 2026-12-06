package interface_adapter.activity_scheduling;

import entity.Activity;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

public class ActivitySchedulingViewModel {

    private List<Activity> activities = new ArrayList<>();
    private String error = "";
    private String successMessage = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public List<Activity> getActivities() {
        return new ArrayList<>(activities);
    }

    public void setActivities(List<Activity> activities) {
        this.activities = new ArrayList<>(activities);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getSuccessMessage() {
        return successMessage;
    }

    public void setSuccessMessage(String successMessage) {
        this.successMessage = successMessage;
    }

    public void firePropertyChanged() {
        support.firePropertyChange(
                "activityScheduling", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }
}
