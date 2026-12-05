package data_access.weather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.Strictness;
import entity.WeatherCity;
import entity.WeatherReading;
import entity.WeatherReading.Condition;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import use_case.weather.WeatherGateway;

/** Translates the Open-Meteo geocoding and current-weather APIs into core weather values. */
public final class OpenMeteoWeatherGateway implements WeatherGateway {
    private static final URI SEARCH_ENDPOINT = URI.create("https://geocoding-api.open-meteo.com/v1/search");
    private static final URI WEATHER_ENDPOINT = URI.create("https://api.open-meteo.com/v1/forecast");
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(4);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(8);

    private final HttpClient client;
    private final URI searchEndpoint;
    private final URI weatherEndpoint;
    private final Gson json = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    public OpenMeteoWeatherGateway() {
        this(HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build(), SEARCH_ENDPOINT, WEATHER_ENDPOINT);
    }

    OpenMeteoWeatherGateway(HttpClient client, URI searchEndpoint, URI weatherEndpoint) {
        this.client = client;
        this.searchEndpoint = searchEndpoint;
        this.weatherEndpoint = weatherEndpoint;
    }

    @Override
    public List<WeatherCity> findCities(String query) throws Failure {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
        JsonObject body = request(searchEndpoint, "name=" + encodedQuery + "&count=6&language=en");
        JsonElement results = body.get("results");
        if (results == null) {
            return List.of();
        }
        if (!results.isJsonArray()) {
            throw new Failure("Open-Meteo returned invalid city results", null);
        }
        List<WeatherCity> cities = new ArrayList<>();
        try {
            for (JsonElement value : results.getAsJsonArray()) {
                if (!value.isJsonObject()) {
                    throw new JsonParseException("Expected a city object");
                }
                JsonObject city = value.getAsJsonObject();
                cities.add(new WeatherCity(text(city, "name", false), text(city, "admin1", true),
                        text(city, "country", true), number(city, "latitude").getAsDouble(),
                        number(city, "longitude").getAsDouble()));
            }
        } catch (JsonParseException | IllegalArgumentException failure) {
            throw new Failure("Open-Meteo returned invalid city results", failure);
        }
        return List.copyOf(cities);
    }

    @Override
    public WeatherReading currentWeather(WeatherCity city) throws Failure {
        JsonObject body = request(weatherEndpoint, "latitude=" + city.getLatitude()
                + "&longitude=" + city.getLongitude() + "&current=weather_code%2Ctemperature_2m");
        JsonElement current = body.get("current");
        if (current == null || !current.isJsonObject()) {
            throw new Failure("Open-Meteo returned no current weather", null);
        }
        try {
            JsonObject conditions = current.getAsJsonObject();
            int code = number(conditions, "weather_code").getAsBigDecimal().intValueExact();
            double temperature = number(conditions, "temperature_2m").getAsDouble();
            return new WeatherReading(conditionFor(code), temperature);
        } catch (JsonParseException | IllegalArgumentException | ArithmeticException failure) {
            throw new Failure("Open-Meteo returned invalid current weather", failure);
        }
    }

    private JsonObject request(URI endpoint, String query) throws Failure {
        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint + "?" + query))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            throw new Failure("Weather request interrupted", failure);
        } catch (IOException failure) {
            throw new Failure("Weather request failed", failure);
        }
        if (response.statusCode() != 200) {
            throw new Failure("Open-Meteo HTTP " + response.statusCode(), null);
        }
        try {
            JsonObject body = json.fromJson(response.body(), JsonObject.class);
            if (body == null || body.has("error")) {
                throw new JsonParseException("Missing successful JSON response");
            }
            return body;
        } catch (JsonParseException failure) {
            throw new Failure("Open-Meteo returned invalid JSON", failure);
        }
    }

    private static String text(JsonObject object, String key, boolean optional) {
        JsonElement value = object.get(key);
        if (optional && (value == null || value.isJsonNull())) {
            return "";
        }
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
            throw new JsonParseException("Expected text for " + key);
        }
        return value.getAsString();
    }

    private static JsonPrimitive number(JsonObject object, String key) {
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException("Expected number for " + key);
        }
        return value.getAsJsonPrimitive();
    }

    /** Groups every documented WMO weather code that Open-Meteo can return. */
    static Condition conditionFor(int code) {
        switch (code) {
            case 0:
                return Condition.CLEAR;
            case 1:
            case 2:
            case 3:
                return Condition.CLOUDY;
            case 45:
            case 48:
                return Condition.FOG;
            case 51:
            case 53:
            case 55:
            case 56:
            case 57:
            case 61:
            case 63:
            case 65:
            case 66:
            case 67:
            case 80:
            case 81:
            case 82:
                return Condition.RAIN;
            case 71:
            case 73:
            case 75:
            case 77:
            case 85:
            case 86:
                return Condition.SNOW;
            case 95:
            case 96:
            case 99:
                return Condition.THUNDERSTORM;
            default:
                return Condition.UNKNOWN;
        }
    }
}
