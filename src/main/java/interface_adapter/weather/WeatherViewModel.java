package interface_adapter.weather;

import entity.WeatherCity;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Optional;
import use_case.weather.WeatherScene;

/** A UI-thread-confined observable snapshot, with no dependency on any Swing component. */
public final class WeatherViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private State state = new State(List.of(), "Search for a city to see its weather.", "", null);

    public State getState() {
        return state;
    }

    public void addListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener("state", listener);
    }

    public void removeListener(PropertyChangeListener listener) {
        changes.removePropertyChangeListener("state", listener);
    }

    void update(State newState) {
        State before = state;
        state = newState;
        changes.firePropertyChange("state", before, newState);
    }

    public static final class State {
        private final List<CityChoice> choices;
        private final String status;
        private final String selectedCityName;
        private final WeatherScene scene;

        State(List<CityChoice> choices, String status, String selectedCityName, WeatherScene scene) {
            this.choices = List.copyOf(choices);
            this.status = status;
            this.selectedCityName = selectedCityName;
            this.scene = scene;
        }

        public List<CityChoice> getChoices() {
            return choices;
        }

        public String getStatus() {
            return status;
        }

        public String getSelectedCityName() {
            return selectedCityName;
        }

        /** Empty means this notification does not replace the current scene. */
        public Optional<WeatherScene> getScene() {
            return Optional.ofNullable(scene);
        }
    }

    public static final class CityChoice {
        private final WeatherCity city;
        private final String label;

        CityChoice(WeatherCity city, String label) {
            this.city = city;
            this.label = label;
        }

        public WeatherCity getCity() {
            return city;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
