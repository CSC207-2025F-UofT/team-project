package data_access;

import org.junit.jupiter.api.Test;

import use_case.weather_forecast.WeatherForecastDay;
import use_case.weather_forecast.WeatherForecastOutputData;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OpenMeteoWeatherGatewayTest {

    @Test
    void testTorontoSevenDayForecast() {

        OpenMeteoWeatherGateway gateway =
                new OpenMeteoWeatherGateway();

        WeatherForecastOutputData result =
                gateway.getForecast("Toronto");

        assertNotNull(result);
        assertEquals("Toronto", result.getCity());

        List<WeatherForecastDay> days =
                result.getForecastDays();

        // The API should return exactly seven days.
        assertNotNull(days);
        assertEquals(7, days.size());

        // Validate the data for every day.
        for (WeatherForecastDay day : days) {

            assertNotNull(day.getDate());
            assertDoesNotThrow(
                    () -> LocalDate.parse(day.getDate()));

            assertTrue(Double.isFinite(day.getMaxTemperature()));
            assertTrue(Double.isFinite(day.getMinTemperature()));

            assertTrue(
                    day.getMinTemperature()
                            <= day.getMaxTemperature());

            assertNotNull(day.getWeatherDescription());

            assertTrue(
                    day.getPrecipitationProbability() >= 0);

            assertTrue(
                    day.getPrecipitationProbability() <= 100);

            System.out.println(
                    day.getDate()
                            + " | High: "
                            + day.getMaxTemperature() + "°C"
                            + " | Low: "
                            + day.getMinTemperature() + "°C"
                            + " | Weather: "
                            + day.getWeatherDescription()
                            + " | Precipitation: "
                            + day.getPrecipitationProbability()
                            + "%"
            );
        }
    }
}

