package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Weather;
import entity.WeatherCondition;
import use_case.WeatherDataAccessInterface;
import use_case.WeatherUnavailableException;

/**
 * The real Toronto forecast, from Open-Meteo (free, no key needed).
 *
 * One request gets the daily weather code and the low and high
 * temperature for the St. George campus. Weather codes are the WMO ones,
 * mapped to our conditions as the README describes.
 *
 * Any failure (no internet, too slow, an error, an answer we can't read)
 * becomes a WeatherUnavailableException, and New Game uses the fallback.
 */
public class OpenMeteoWeatherDataAccessObject implements WeatherDataAccessInterface {

    public static final String BASE_URL = "https://api.open-meteo.com";
    /** St. George campus. */
    static final double LATITUDE = 43.6629;
    static final double LONGITUDE = -79.3957;

    private final HttpClient client;
    private final String baseUrl;
    private final Duration timeout;

    /** @param timeout how long to wait for the forecast before giving up */
    public OpenMeteoWeatherDataAccessObject(Duration timeout) {
        this(BASE_URL, timeout);
    }

    /** @param baseUrl where to send the request; tests pass a local test server */
    OpenMeteoWeatherDataAccessObject(String baseUrl, Duration timeout) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    @Override
    public List<Weather> getForecast(int days) throws WeatherUnavailableException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(buildUrl(days)))
                .timeout(timeout)
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException ex) {
            throw new WeatherUnavailableException("the forecast could not be fetched: " + ex, ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new WeatherUnavailableException("the forecast request was interrupted", ex);
        }

        if (response.statusCode() != 200) {
            throw new WeatherUnavailableException("Open-Meteo answered with status " + response.statusCode());
        }
        return parse(response.body(), days);
    }

    String buildUrl(int days) {
        return baseUrl + "/v1/forecast"
                + "?latitude=" + LATITUDE
                + "&longitude=" + LONGITUDE
                + "&daily=weather_code,temperature_2m_max,temperature_2m_min"
                + "&timezone=America%2FToronto"
                + "&forecast_days=" + days;
    }

    /**
     * Reads Open-Meteo's answer, which looks like
     * {"daily": {"weather_code": [63, ...], "temperature_2m_min": [3.1, ...],
     *            "temperature_2m_max": [11.0, ...]}}.
     */
    static List<Weather> parse(String body, int days) throws WeatherUnavailableException {
        try {
            JSONObject daily = new JSONObject(body).getJSONObject("daily");
            JSONArray codes = daily.getJSONArray("weather_code");
            JSONArray lows = daily.getJSONArray("temperature_2m_min");
            JSONArray highs = daily.getJSONArray("temperature_2m_max");

            int available = Math.min(codes.length(), Math.min(lows.length(), highs.length()));
            if (available < days) {
                throw new WeatherUnavailableException("the forecast only had " + available + " days");
            }

            List<Weather> forecast = new ArrayList<Weather>();
            for (int i = 0; i < days; i++) {
                forecast.add(Weather.of(conditionFor(codes.getInt(i)), lows.getDouble(i), highs.getDouble(i)));
            }
            return forecast;
        } catch (JSONException ex) {
            throw new WeatherUnavailableException("the forecast was not in the expected shape", ex);
        }
    }

    /**
     * Maps a WMO weather code to our condition: 0–1 clear; 2–3, 45, 48
     * cloudy; 51–67, 80–82, 95–99 rain; 71–77, 85–86 snow. Anything else
     * counts as cloudy, which changes nothing in the game.
     */
    static WeatherCondition conditionFor(int code) {
        if (code <= 1) {
            return WeatherCondition.CLEAR;
        }
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82) || (code >= 95 && code <= 99)) {
            return WeatherCondition.RAIN;
        }
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) {
            return WeatherCondition.SNOW;
        }
        return WeatherCondition.CLOUDY;
    }
}
