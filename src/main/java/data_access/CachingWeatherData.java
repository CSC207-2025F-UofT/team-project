package data_access;

import entity.WeatherData;
import use_case.algorithm.WeatherDataAccessInterface;

public class CachingWeatherData implements WeatherDataAccessInterface {

    private final WeatherDataAccessInterface weatherDataAccess;
    private WeatherData cachedWeather;
    private String cachedZipCode;
    private String cachedCountryCode;
    private long lastFetchTime;

    private static final long CACHE_DURATION = 5 * 60 * 1000;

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