package data_access;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import entity.Weather;
import entity.WeatherCondition;
import use_case.WeatherDataAccessInterface;

/**
 * Made-up Toronto weather for when the real forecast can't be fetched.
 *
 * It is seeded, so the same seed always gives the same week. In the game
 * the seed is today's date: two new games started offline on the same day
 * get the same weather, like they would with the real forecast.
 *
 * It never fails, which is what makes it a safe fallback.
 */
public class FallbackWeatherDataAccessObject implements WeatherDataAccessInterface {

    /** The conditions to pick from. Clear and cloudy appear twice so most days are mild. */
    private static final WeatherCondition[] CONDITIONS = {
        WeatherCondition.CLEAR, WeatherCondition.CLEAR,
        WeatherCondition.CLOUDY, WeatherCondition.CLOUDY,
        WeatherCondition.RAIN, WeatherCondition.SNOW,
    };

    private final long seed;

    /** Seeded with today's date. */
    public FallbackWeatherDataAccessObject() {
        this(LocalDate.now().toEpochDay());
    }

    public FallbackWeatherDataAccessObject(long seed) {
        this.seed = seed;
    }

    @Override
    public List<Weather> getForecast(int days) {
        Random random = new Random(seed);
        List<Weather> forecast = new ArrayList<Weather>();
        for (int i = 0; i < days; i++) {
            WeatherCondition sky = CONDITIONS[random.nextInt(CONDITIONS.length)];
            // A believable Toronto day: lows from -10 to 9 °C, highs 2 to 9 degrees warmer.
            // Snow gets a colder day so it doesn't snow at 9 °C.
            int low = sky == WeatherCondition.SNOW ? -10 + random.nextInt(9) : -10 + random.nextInt(20);
            int high = low + 2 + random.nextInt(8);
            forecast.add(Weather.of(sky, low, high));
        }
        return forecast;
    }
}
