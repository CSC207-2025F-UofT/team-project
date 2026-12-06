package interface_adapter.activity_recommendation;

import entity.RecommendedActivity;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActivityRecommendationsViewModel {

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    private String destination = "";
    private String error = "";

    private List<RecommendedActivity> recommendations =
            new ArrayList<>();

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination =
                destination == null ? "" : destination;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error == null ? "" : error;
    }

    public List<RecommendedActivity> getRecommendations() {
        return Collections.unmodifiableList(
                recommendations);
    }

    public void setRecommendations(
            List<RecommendedActivity> recommendations) {

        this.recommendations =
                new ArrayList<>(recommendations);
    }

    public void clear() {
        destination = "";
        error = "";
        recommendations.clear();
        firePropertyChanged();
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    public void firePropertyChanged() {
        support.firePropertyChange(
                "recommendations", null, this);
    }
}
