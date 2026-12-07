package data_access;

import com.sun.net.httpserver.HttpServer;
import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import use_case.WeatherUnavailableException;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the Open-Meteo client against a small local test server, so they
 * never use the internet.
 */
class OpenMeteoWeatherDataAccessObjectTest {

    /** A real answer from Open-Meteo for campus (fog, two rainy days, clouds). */
    private static final String SAMPLE = """
            {"latitude":43.67,"longitude":-79.37,"timezone":"America/Toronto",
             "daily":{"time":["2026-12-05","2026-12-06","2026-12-07","2026-12-08",
                              "2026-12-09","2026-12-10","2026-12-11"],
                      "weather_code":[45,63,63,3,2,45,3],
                      "temperature_2m_max":[11.9,11.0,12.3,8.5,7.4,6.0,6.7],
                      "temperature_2m_min":[3.7,3.9,3.1,1.9,2.6,3.7,2.7]}}
            """;

    private HttpServer server;
    private String lastQuery;

    /** Starts a test server that answers every request with this status and body after a delay. */
    private String serve(int status, String body, long delayMillis) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/forecast", exchange -> {
            lastQuery = exchange.getRequestURI().getQuery();
            try {
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private static OpenMeteoWeatherDataAccessObject client(String url, long timeoutMillis) {
        return new OpenMeteoWeatherDataAccessObject(url, Duration.ofMillis(timeoutMillis));
    }

    @Test
    void readsAWeekOfWeather() throws Exception {
        String url = serve(200, SAMPLE, 0);

        List<Weather> forecast = client(url, 2000).getForecast(7);

        assertEquals(7, forecast.size());
        assertEquals(WeatherCondition.CLOUDY, forecast.get(0).getCondition());
        assertEquals(WeatherCondition.RAIN, forecast.get(1).getCondition());
        assertEquals(3.9, forecast.get(1).getLowC());
        assertEquals(11.0, forecast.get(1).getHighC());
    }

    @Test
    void asksForCampusWeatherInTorontoTime() throws Exception {
        String url = serve(200, SAMPLE, 0);

        client(url, 2000).getForecast(7);

        assertTrue(lastQuery.contains("latitude=43.6629"));
        assertTrue(lastQuery.contains("longitude=-79.3957"));
        assertTrue(lastQuery.contains("daily=weather_code,temperature_2m_max,temperature_2m_min"));
        assertTrue(lastQuery.contains("timezone=America/Toronto"));
        assertTrue(lastQuery.contains("forecast_days=7"));
    }

    @Test
    void aServerErrorMeansNoForecast() throws Exception {
        String url = serve(500, "{\"error\":true}", 0);

        assertThrows(WeatherUnavailableException.class, () -> client(url, 2000).getForecast(7));
    }

    @Test
    void aSlowServerMeansNoForecast() throws Exception {
        String url = serve(200, SAMPLE, 1000);

        assertThrows(WeatherUnavailableException.class, () -> client(url, 100).getForecast(7));
    }

    @Test
    void noServerMeansNoForecast() throws Exception {
        String url = serve(200, SAMPLE, 0);
        server.stop(0);
        server = null;

        assertThrows(WeatherUnavailableException.class, () -> client(url, 500).getForecast(7));
    }

    @Test
    void anAnswerInTheWrongShapeMeansNoForecast() throws Exception {
        String url = serve(200, "{\"daily\":{\"weather_code\":\"oops\"}}", 0);

        assertThrows(WeatherUnavailableException.class, () -> client(url, 2000).getForecast(7));
    }

    @Test
    void tooFewDaysMeansNoForecast() {
        String threeDays = """
                {"daily":{"weather_code":[0,1,2],"temperature_2m_max":[1,2,3],"temperature_2m_min":[0,0,0]}}
                """;

        assertThrows(WeatherUnavailableException.class,
                () -> OpenMeteoWeatherDataAccessObject.parse(threeDays, 7));
    }

    @Test
    void mapsWeatherCodesToConditions() {
        assertEquals(WeatherCondition.CLEAR, OpenMeteoWeatherDataAccessObject.conditionFor(0));
        assertEquals(WeatherCondition.CLEAR, OpenMeteoWeatherDataAccessObject.conditionFor(1));
        assertEquals(WeatherCondition.CLOUDY, OpenMeteoWeatherDataAccessObject.conditionFor(2));
        assertEquals(WeatherCondition.CLOUDY, OpenMeteoWeatherDataAccessObject.conditionFor(3));
        assertEquals(WeatherCondition.CLOUDY, OpenMeteoWeatherDataAccessObject.conditionFor(45));
        assertEquals(WeatherCondition.CLOUDY, OpenMeteoWeatherDataAccessObject.conditionFor(48));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(51));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(67));
        assertEquals(WeatherCondition.SNOW, OpenMeteoWeatherDataAccessObject.conditionFor(71));
        assertEquals(WeatherCondition.SNOW, OpenMeteoWeatherDataAccessObject.conditionFor(77));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(80));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(82));
        assertEquals(WeatherCondition.SNOW, OpenMeteoWeatherDataAccessObject.conditionFor(85));
        assertEquals(WeatherCondition.SNOW, OpenMeteoWeatherDataAccessObject.conditionFor(86));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(95));
        assertEquals(WeatherCondition.RAIN, OpenMeteoWeatherDataAccessObject.conditionFor(99));
    }

    @Test
    void extremeTemperaturesOverrideTheCode() throws Exception {
        String frozen = """
                {"daily":{"weather_code":[0],"temperature_2m_max":[-12],"temperature_2m_min":[-22]}}
                """;

        assertEquals(WeatherCondition.EXTREME_TEMP,
                OpenMeteoWeatherDataAccessObject.parse(frozen, 1).get(0).getCondition());
    }
}
