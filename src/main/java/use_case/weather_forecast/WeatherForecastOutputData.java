package use_case.weather_forecast;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

public class WeatherForecastOutputData {

    private final String city;
    private final List<WeatherForecastDay> forecastDays;

    public WeatherForecastOutputData(
            String city,
            List<WeatherForecastDay> forecastDays) {

        this.city = city;
        this.forecastDays = Collections.unmodifiableList(
                new ArrayList<>(forecastDays));
    }

    public String getCity() {
        return city;
    }

    public List<WeatherForecastDay> getForecastDays() {
        return forecastDays;
    }
}


