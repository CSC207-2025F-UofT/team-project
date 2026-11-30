package use_case.algorithm;

import entity.WeatherData;

public interface WeatherDataAccessInterface {
    public WeatherData getWeather(String zipCode, String countryCode);

}
