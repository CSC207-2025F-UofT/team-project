package use_case.algorithm;

import entity.WeatherData;

public interface WeatherDataAccessInterface {
  WeatherData getWeather(String zipCode, String countryCode);
}
