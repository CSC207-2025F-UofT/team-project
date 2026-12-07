package use_case.algorithm;

import entity.WeatherData;

/**
 * Gateway interface for retrieving current weather data by location.
 */
public interface WeatherDataAccessInterface {

  /**
   * Retrieves weather information for the specified location.
   *
   * @param zipCode     postal or zip code
   * @param countryCode ISO country code
   * @return current {@link WeatherData}, or {@code null} if unavailable
   */
  WeatherData getWeather(String zipCode, String countryCode);
}