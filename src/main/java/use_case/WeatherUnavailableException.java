package use_case;

/**
 * Thrown when the real forecast can't be had: no internet, a slow or
 * failing server, or an answer we can't read. New Game catches it and
 * uses the fallback weather instead.
 */
public class WeatherUnavailableException extends Exception {

    public WeatherUnavailableException(String message) {
        super(message);
    }

    public WeatherUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
