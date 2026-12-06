package interface_adapter.weather_forecast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import use_case.weather_forecast.WeatherForecastDay;
import use_case.weather_forecast.WeatherForecastOutputBoundary;
import use_case.weather_forecast.WeatherForecastOutputData;

public class WeatherForecastPresenter
        implements WeatherForecastOutputBoundary {

    private final WeatherForecastViewModel viewModel;

    public WeatherForecastPresenter(
            WeatherForecastViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            WeatherForecastOutputData outputData) {

        List<String> formattedDays = new ArrayList<>();

        for (WeatherForecastDay day : outputData.getForecastDays()) {

            String formatted = String.format(
                    Locale.US,
                    "%s  |  High: %.1f°C  |  Low: %.1f°C"
                            + "  |  %s  |  Precipitation: %d%%",
                    day.getDate(),
                    day.getMaxTemperature(),
                    day.getMinTemperature(),
                    day.getWeatherDescription(),
                    day.getPrecipitationProbability()
            );

            formattedDays.add(formatted);
        }

        viewModel.setCity(outputData.getCity());
        viewModel.setForecastDays(formattedDays);
        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setCity("");
        viewModel.setForecastDays(new ArrayList<>());
        viewModel.setError(errorMessage);
        viewModel.firePropertyChanged();
    }
}

