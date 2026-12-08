package data_access;

import org.junit.jupiter.api.Test;
import use_case.weather_forecast.WeatherForecastDay;
import use_case.weather_forecast.WeatherForecastOutputData;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class OpenMeteoWeatherGatewayTest {
    @Test
    void usesGeocodedCoordinatesAndParsesDailyForecast() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/search", 200,
                    "{\"results\":[{\"name\":\"New York\",\"latitude\":40.71,\"longitude\":-74.01}]}");
            server.respond("/forecast", 200, "{\"daily\":{"
                    + "\"time\":[\"2026-12-07\",\"2026-12-08\"],"
                    + "\"temperature_2m_max\":[4.5,6],\"temperature_2m_min\":[-2,1],"
                    + "\"weather_code\":[0,61],\"precipitation_probability_max\":[0,80]}}");
            OpenMeteoWeatherGateway gateway = gateway(server);

            WeatherForecastOutputData forecast = gateway.getForecast("New York");

            assertEquals("New York", forecast.getCity());
            assertTrue(server.nextRequest().getRawQuery().startsWith("name=New+York&"));
            String forecastQuery = server.nextRequest().getQuery();
            assertTrue(forecastQuery.startsWith("latitude=40.71&longitude=-74.01&"));
            assertTrue(forecastQuery.endsWith("&forecast_days=7"));
            assertEquals(2, forecast.getForecastDays().size());
            assertEquals("Clear sky", forecast.getForecastDays().get(0).getWeatherDescription());
            WeatherForecastDay secondDay = forecast.getForecastDays().get(1);
            assertEquals("2026-12-08", secondDay.getDate());
            assertEquals(6.0, secondDay.getMaxTemperature());
            assertEquals(1.0, secondDay.getMinTemperature());
            assertEquals("Rainy", secondDay.getWeatherDescription());
            assertEquals(80, secondDay.getPrecipitationProbability());
        }
    }

    @Test
    void reportsUnknownCity() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/search", 200, "{\"results\":[]}");
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                    () -> gateway(server).getForecast("Unknown city"));
            assertEquals("City not found.", error.getMessage());
        }
    }

    @Test
    void reportsServiceError() throws IOException {
        try (FixtureHttpServer server = new FixtureHttpServer()) {
            server.respond("/search", 503, "Service unavailable");
            RuntimeException error = assertThrows(RuntimeException.class,
                    () -> gateway(server).getForecast("Toronto"));
            assertEquals("Weather API request failed.", error.getMessage());
        }
    }

    private OpenMeteoWeatherGateway gateway(FixtureHttpServer server) {
        return new OpenMeteoWeatherGateway(server.url("/search"), server.url("/forecast"));
    }
}
