package use_case.weather;

import entity.WeatherCity;
import entity.WeatherReading;
import java.util.List;

/** Application-owned port; normal no-match is an empty list, not a provider failure. */
public interface WeatherGateway {
    List<WeatherCity> findCities(String query) throws Failure;

    WeatherReading currentWeather(WeatherCity city) throws Failure;

    /** Network, remote response or decoding failure, distinct from an empty search. */
    final class Failure extends Exception {
        private static final long serialVersionUID = 1L;

        public Failure(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
