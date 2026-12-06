package interface_adapter.weather_forecast;

import use_case.weather_forecast.WeatherForecastInputBoundary;
import use_case.weather_forecast.WeatherForecastInputData;

public class WeatherForecastController {

    private final WeatherForecastInputBoundary interactor;

    public WeatherForecastController(
            WeatherForecastInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String city) {

        WeatherForecastInputData inputData =
                new WeatherForecastInputData(city);

        interactor.execute(inputData);
    }
}

