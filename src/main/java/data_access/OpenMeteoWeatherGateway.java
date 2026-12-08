package data_access;

import java.util.List;
import java.util.ArrayList;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.json.JSONArray;
import org.json.JSONObject;

import use_case.weather_forecast.WeatherForecastGateway;
import use_case.weather_forecast.WeatherForecastOutputData;
import use_case.weather_forecast.WeatherForecastDay;

public class OpenMeteoWeatherGateway
        implements WeatherForecastGateway {

    private final String geocodingUrl;
    private final String forecastUrl;
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public OpenMeteoWeatherGateway() {
        this("https://geocoding-api.open-meteo.com/v1/search",
                "https://api.open-meteo.com/v1/forecast");
    }

    OpenMeteoWeatherGateway(String geocodingUrl, String forecastUrl) {
        this.geocodingUrl = geocodingUrl;
        this.forecastUrl = forecastUrl;
    }

    @Override
    public WeatherForecastOutputData getForecast(String city) {

        // Step 1: Find the city's coordinates.
        String encodedCity = URLEncoder.encode(
                city, StandardCharsets.UTF_8);

        String locationUrl =
                geocodingUrl
                        + "?name=" + encodedCity
                        + "&count=1&language=en&format=json";

        JSONObject locationJson = requestJson(locationUrl);

        JSONArray results = locationJson.optJSONArray("results");

        if (results == null || results.length() == 0) {
            throw new IllegalArgumentException("City not found.");
        }

        JSONObject location = results.getJSONObject(0);

        double latitude = location.getDouble("latitude");
        double longitude = location.getDouble("longitude");
        String cityName = location.getString("name");

        // Step 2: Request today's forecast.
        String weatherUrl =
                forecastUrl
                        + "?latitude=" + latitude
                        + "&longitude=" + longitude
                        + "&daily=temperature_2m_max,temperature_2m_min,"
                        + "weather_code,precipitation_probability_max"
                        + "&timezone=auto&forecast_days=7";


        JSONObject weatherJson = requestJson(weatherUrl);
        JSONObject daily = weatherJson.getJSONObject("daily");

        JSONArray dates = daily.getJSONArray("time");
        JSONArray maxTemperatures =
                daily.getJSONArray("temperature_2m_max");
        JSONArray minTemperatures =
                daily.getJSONArray("temperature_2m_min");
        JSONArray weatherCodes =
                daily.getJSONArray("weather_code");
        JSONArray precipitationProbabilities =
                daily.getJSONArray("precipitation_probability_max");

        List<WeatherForecastDay> forecastDays = new ArrayList<>();

        for (int i = 0; i < dates.length(); i++) {

            String date = dates.getString(i);
            double maxTemperature = maxTemperatures.getDouble(i);
            double minTemperature = minTemperatures.getDouble(i);
            int weatherCode = weatherCodes.getInt(i);
            int precipitationProbability =
                    precipitationProbabilities.getInt(i);

            String description = describeWeather(weatherCode);

            WeatherForecastDay day = new WeatherForecastDay(
                    date,
                    maxTemperature,
                    minTemperature,
                    description,
                    precipitationProbability
            );

            forecastDays.add(day);
        }

        return new WeatherForecastOutputData(
                cityName,
                forecastDays
        );

    }

    private JSONObject requestJson(String url) {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new RuntimeException(
                        "Weather API request failed.");
            }

            return new JSONObject(response.body());

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to connect to weather API.", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(
                    "Weather request interrupted.", e);
        }
    }

    private String describeWeather(int code) {

        if (code == 0) {
            return "Clear sky";
        } else if (code <= 3) {
            return "Partly cloudy";
        } else if (code <= 48) {
            return "Foggy";
        } else if (code <= 57) {
            return "Drizzle";
        } else if (code <= 67) {
            return "Rainy";
        } else if (code <= 77) {
            return "Snowy";
        } else if (code <= 82) {
            return "Rain showers";
        } else if (code <= 86) {
            return "Snow showers";
        } else if (code <= 99) {
            return "Thunderstorm";
        }

        return "Unknown";
    }
}

