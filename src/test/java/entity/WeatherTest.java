package entity;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeatherTest {

    private static final Location FOOD_TRUCKS = new Location("food_trucks", "Food Trucks", "Lunch.",
            Set.of(), true, List.of(), List.of());
    private static final Location ROBARTS = new Location("robarts", "Robarts", "Books.",
            Set.of(), false, List.of(), List.of());

    @Test
    void keepsTheSkyConditionOnANormalDay() {
        Weather weather = Weather.of(WeatherCondition.RAIN, 3.1, 11.0);

        assertEquals(WeatherCondition.RAIN, weather.getCondition());
        assertEquals(1.15, weather.getDifficulty());
        assertEquals(1.2, weather.getEnergyLossMultiplier());
    }

    @Test
    void extremeColdOrHeatOverridesTheSky() {
        assertEquals(WeatherCondition.EXTREME_TEMP, Weather.of(WeatherCondition.CLEAR, -16, -8).getCondition());
        assertEquals(WeatherCondition.EXTREME_TEMP, Weather.of(WeatherCondition.CLEAR, 22, 31).getCondition());
    }

    @Test
    void theLimitsThemselvesAreNotExtreme() {
        assertEquals(WeatherCondition.CLEAR, Weather.of(WeatherCondition.CLEAR, -15, -5).getCondition());
        assertEquals(WeatherCondition.CLEAR, Weather.of(WeatherCondition.CLEAR, 20, 30).getCondition());
    }

    @Test
    void snowAndExtremeTemperaturesCloseOnlyBadWeatherBuildings() {
        Weather snow = Weather.of(WeatherCondition.SNOW, -5, 0);
        Weather extreme = Weather.of(WeatherCondition.CLOUDY, -20, -12);
        Weather rain = Weather.of(WeatherCondition.RAIN, 2, 6);

        assertTrue(snow.closes(FOOD_TRUCKS));
        assertTrue(extreme.closes(FOOD_TRUCKS));
        assertFalse(rain.closes(FOOD_TRUCKS));
        assertFalse(snow.closes(ROBARTS));
    }

    @Test
    void describesTheDayForThePlayer() {
        assertEquals("Rain, 3 to 11 °C", Weather.of(WeatherCondition.RAIN, 3.1, 11.0).describe());
        assertEquals("Snow, -6 to -1 °C", Weather.of(WeatherCondition.SNOW, -5.6, -1.2).describe());
    }
}
