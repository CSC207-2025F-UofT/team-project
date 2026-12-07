package use_case.algorithm;

import entity.WeatherData;

/**
 * Defines the operations required to retrieve weather data.
 */
public interface WeatherDataAccessInterface {

  /**
   * Retrieves weather data for the specified location.
   *
   * @param zipCode the postal or zip code of the location
   * @param countryCode the two-letter country code
   * @return the weather data for the specified location
   */
  WeatherData getWeather(String zipCode, String countryCode);
}
