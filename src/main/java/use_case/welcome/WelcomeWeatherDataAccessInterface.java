package use_case.welcome;

import entity.WeatherData;

/**
 * What the welcome use case needs from the weather API. OpenWeatherData implements this.
 */
public interface WelcomeWeatherDataAccessInterface {
  WeatherData getWeather(String zipCode, String countryCode);
}
