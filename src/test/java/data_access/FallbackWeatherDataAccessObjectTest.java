package data_access;

import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FallbackWeatherDataAccessObjectTest {

    private static List<String> describe(List<Weather> forecast) {
        return forecast.stream().map(Weather::describe).toList();
    }

    @Test
    void givesTheAskedNumberOfDays() {
        assertEquals(7, new FallbackWeatherDataAccessObject(1).getForecast(7).size());
    }

    @Test
    void theSameSeedGivesTheSameWeek() {
        List<String> first = describe(new FallbackWeatherDataAccessObject(42).getForecast(7));
        List<String> second = describe(new FallbackWeatherDataAccessObject(42).getForecast(7));

        assertEquals(first, second);
    }

    @Test
    void differentSeedsGiveDifferentWeeks() {
        assertNotEquals(describe(new FallbackWeatherDataAccessObject(1).getForecast(7)),
                describe(new FallbackWeatherDataAccessObject(2).getForecast(7)));
    }

    @Test
    void temperaturesAreBelievableAndItOnlySnowsWhenItIsCold() {
        for (long seed = 0; seed < 200; seed++) {
            for (Weather day : new FallbackWeatherDataAccessObject(seed).getForecast(7)) {
                assertTrue(day.getLowC() < day.getHighC());
                assertTrue(day.getLowC() >= -10 && day.getHighC() <= 19);
                if (day.getCondition() == WeatherCondition.SNOW) {
                    assertTrue(day.getLowC() <= -2);
                }
            }
        }
    }
}
