package data_access;

import entity.WeatherData;
import use_case.algorithm.WeatherDataAccessInterface;
import use_case.welcome.WelcomeWeatherDataAccessInterface;

/**
 * Caches weather data to reduce redundant external API calls.
 */
public class CachingWeatherData implements WeatherDataAccessInterface,
    WelcomeWeatherDataAccessInterface {

  private final WeatherDataAccessInterface weatherDataAccess;
  private WeatherData cachedWeather;
  private String cachedZipCode;
  private String cachedCountryCode;
  private long lastFetchTime;

  private static final long CACHE_DURATION = 5 * 60 * 1000;

  /**
   * Creates a caching wrapper around the weather data access implementation.
   *
   * @param weatherDataAccess the underlying weather data access object
   */
  public CachingWeatherData(WeatherDataAccessInterface weatherDataAccess) {
    this.weatherDataAccess = weatherDataAccess;
  }

  @Override
  public WeatherData getWeather(String zipCode, String countryCode) {
    long currentTime = System.currentTimeMillis();

    if (cachedWeather != null
        && zipCode.equals(cachedZipCode)
        && countryCode.equals(cachedCountryCode)
        && currentTime - lastFetchTime < CACHE_DURATION) {
      return cachedWeather;
    }

    WeatherData weather = weatherDataAccess.getWeather(zipCode, countryCode);

    if (weather != null) {
      cachedWeather = weather;
      cachedZipCode = zipCode;
      cachedCountryCode = countryCode;
      lastFetchTime = System.currentTimeMillis();
    }

    return weather;
  }

}
