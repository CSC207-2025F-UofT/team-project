package org.example.citywatch.interface_adapter.incident_preferences;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

public final class IncidentPreferencesViewModel {
    private final PropertyChangeSupport changes =
            new PropertyChangeSupport(this);

    private PreferencesState preferences;
    private String error = "";

    public PreferencesState getPreferences() {
        return preferences;
    }

    public String getError() {
        return error;
    }

    public void showPreferences(PreferencesState preferences) {
        this.preferences = preferences;
        error = "";
        changes.firePropertyChange("preferences", null, preferences);
    }

    public void showError(String message) {
        error = message == null || message.isBlank()
                ? "Could not complete the operation. Please retry."
                : message;

        changes.firePropertyChange("error", null, error);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }

    public static final class PreferencesState {
        public final Set<String> categories;
        public final Optional<Duration> maximumAge;
        public final boolean includeUnknownTimes;
        public final double proximityWeight;
        public final double recencyWeight;
        public final double categoryWeight;
        public final double severityWeight;
        public final boolean saved;

        PreferencesState(
                Set<String> categories,
                Optional<Duration> maximumAge,
                boolean includeUnknownTimes,
                double proximityWeight,
                double recencyWeight,
                double categoryWeight,
                double severityWeight,
                boolean saved) {
            this.categories = Set.copyOf(categories);
            this.maximumAge = maximumAge;
            this.includeUnknownTimes = includeUnknownTimes;
            this.proximityWeight = proximityWeight;
            this.recencyWeight = recencyWeight;
            this.categoryWeight = categoryWeight;
            this.severityWeight = severityWeight;
            this.saved = saved;
        }
    }
}