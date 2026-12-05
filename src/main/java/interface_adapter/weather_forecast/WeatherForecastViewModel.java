package interface_adapter.weather_forecast;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class WeatherForecastViewModel {

    private String city = "";
    private List<String> forecastDays = Collections.emptyList();
    private String error = "";

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<String> getForecastDays() {
        return forecastDays;
    }

    public void setForecastDays(List<String> forecastDays) {
        this.forecastDays = Collections.unmodifiableList(
                new ArrayList<>(forecastDays));
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("weather", null, this);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
}


