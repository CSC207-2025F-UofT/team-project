package data_access;

import entity.WeatherData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class WeatherDataTest {
    @Test
    void storesTemperatureAndCondition() {
        WeatherData weather = new WeatherData(12.3, "Rain");
        assertEquals(12.3, weather.getTemperature());
        assertEquals("Rain", weather.getCondition());
    }

    @ParameterizedTest
    @CsvSource({"-11,-10", "31,10", "-10.6,-10", "30.6,10"})
    void extremeTemperaturesHaveOneWarmthLevel(double temperature, int level) {
        assertEquals(List.of(level), new WeatherData(temperature, "Clear").getWarmthLevels());
    }

    @ParameterizedTest
    @CsvSource({"-10,-10,-8", "-5,-7,-5", "0,-5,-3", "5,-2,0",
            "12,1,3", "12.6,2,4", "30,10,12", "30.4,10,12"})
    void middleTemperaturesFollowCurrentWarmthFormula(double temperature, int first, int second) {
        assertEquals(List.of(first, second), new WeatherData(temperature, "Clouds").getWarmthLevels());
    }

    @Test
    void containsSupportedWeatherConditions() {
        assertEquals(List.of("Thunderstorm", "Drizzle", "Rain", "Snow", "Mist", "Smoke",
                        "Haze", "Dust", "Fog", "Sand", "Ash", "Squall", "Tornado", "Clear", "Clouds"),
                new WeatherData(0, "Snow").getAllConditions());
    }
}
