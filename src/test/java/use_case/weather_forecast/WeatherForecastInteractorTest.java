package use_case.weather_forecast;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WeatherForecastInteractorTest {
    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void trimsCityAndPresentsForecast() {
        WeatherForecastOutputData forecast = new WeatherForecastOutputData("Toronto",
                List.of(new WeatherForecastDay("2026-12-07", 4, -2, "Clear sky", 0)));
        WeatherForecastInteractor interactor = new WeatherForecastInteractor(city -> {
            assertEquals("Toronto", city);
            return forecast;
        }, presenter);

        interactor.execute(new WeatherForecastInputData(" Toronto "));

        assertSame(forecast, presenter.forecast);
        assertNull(presenter.error);
    }

    @Test
    void rejectsBlankCityBeforeCallingGateway() {
        WeatherForecastInteractor interactor = new WeatherForecastInteractor(
                city -> fail("Blank city must be rejected before calling the gateway"), presenter);

        interactor.execute(new WeatherForecastInputData("  "));

        assertEquals("Please enter a city.", presenter.error);
        assertNull(presenter.forecast);
    }

    @Test
    void reportsUnavailableForecast() {
        new WeatherForecastInteractor(city -> null, presenter)
                .execute(new WeatherForecastInputData("Toronto"));

        assertEquals("Weather information is unavailable.", presenter.error);
        assertNull(presenter.forecast);
    }

    @Test
    void reportsGatewayFailure() {
        WeatherForecastInteractor interactor = new WeatherForecastInteractor(city -> {
            throw new IllegalStateException("Service unavailable");
        }, presenter);

        interactor.execute(new WeatherForecastInputData("Toronto"));

        assertEquals("Unable to retrieve the weather forecast.", presenter.error);
        assertNull(presenter.forecast);
    }

    private static class RecordingPresenter implements WeatherForecastOutputBoundary {
        private WeatherForecastOutputData forecast;
        private String error;

        @Override
        public void prepareSuccessView(WeatherForecastOutputData outputData) {
            forecast = outputData;
        }

        @Override
        public void prepareFailView(String message) {
            error = message;
        }
    }
}
