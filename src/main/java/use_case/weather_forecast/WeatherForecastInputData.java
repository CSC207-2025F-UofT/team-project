package use_case.weather_forecast;

public class WeatherForecastInputData {

    private final String city;

    public WeatherForecastInputData(String city) {
        this.city = city;
    }

    public String getCity() {
        return city;
    }
}

