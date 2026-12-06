package use_case.weather_forecast;

public interface WeatherForecastGateway {
    WeatherForecastOutputData getForecast(String city);
}
