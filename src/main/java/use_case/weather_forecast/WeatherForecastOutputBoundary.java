package use_case.weather_forecast;

public interface WeatherForecastOutputBoundary {
    void prepareSuccessView(WeatherForecastOutputData outputData);
    void prepareFailView(String errorMessage);

}

