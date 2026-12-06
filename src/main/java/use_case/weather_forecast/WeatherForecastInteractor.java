package use_case.weather_forecast;

public class WeatherForecastInteractor
        implements WeatherForecastInputBoundary {

    private final WeatherForecastGateway gateway;
    private final WeatherForecastOutputBoundary presenter;

    public WeatherForecastInteractor(
            WeatherForecastGateway gateway,
            WeatherForecastOutputBoundary presenter) {

        this.gateway = gateway;
        this.presenter = presenter;
    }

    @Override
    public void execute(WeatherForecastInputData inputData) {

        if (inputData == null
                || inputData.getCity() == null
                || inputData.getCity().trim().isEmpty()) {
            presenter.prepareFailView("Please enter a city.");
            return;
        }

        String city = inputData.getCity().trim();

        WeatherForecastOutputData outputData;

        try {
            outputData = gateway.getForecast(city);
        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to retrieve the weather forecast."
            );
            return;
        }

        if (outputData == null) {
            presenter.prepareFailView(
                    "Weather information is unavailable."
            );
            return;
        }

        presenter.prepareSuccessView(outputData);
    }
}

