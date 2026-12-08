package use_case;

import java.util.List;

import entity.Weather;

/**
 * Gets the weather for the coming week in Toronto.
 *
 * The real one asks Open-Meteo; the fallback makes up believable weather
 * so the game still works offline. New Game uses the real one and falls
 * back when it throws.
 */
public interface WeatherDataAccessInterface {

    /**
     * @param days how many days, starting today
     * @return one Weather per day, today first
     * @throws WeatherUnavailableException if the forecast could not be fetched or read
     */
    List<Weather> getForecast(int days) throws WeatherUnavailableException;
}
