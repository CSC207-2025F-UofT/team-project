package data_access.weather;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import entity.WeatherCity;
import entity.WeatherReading;
import entity.WeatherReading.Condition;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import use_case.weather.WeatherGateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Loopback HTTP only: these tests never use the public weather service. */
class OpenMeteoWeatherGatewayTest {
    private HttpServer server;
    private OpenMeteoWeatherGateway gateway;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String base = "http://127.0.0.1:" + server.getAddress().getPort();
        gateway = new OpenMeteoWeatherGateway(HttpClient.newHttpClient(),
                URI.create(base + "/search"), URI.create(base + "/forecast"));
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void citySearchEncodesInputAndPreservesRegionsAndCoordinates() throws Exception {
        AtomicReference<String> query = new AtomicReference<>();
        server.createContext("/search", exchange -> {
            query.set(exchange.getRequestURI().getRawQuery());
            reply(exchange, 200, "{\"results\":[{\"name\":\"Québec\",\"admin1\":\"Québec\","
                    + "\"country\":\"Canada\",\"latitude\":46.8,\"longitude\":-71.2},{\"name\":\"Québec\","
                    + "\"latitude\":45.4,\"longitude\":-73.1}]}");
        });
        List<WeatherCity> found = gateway.findCities("Québec Est");
        assertTrue(query.get().contains("name=Qu%C3%A9bec+Est"));
        assertEquals(2, found.size());
        assertEquals("Québec", found.get(0).getRegion());
        assertEquals("Canada", found.get(0).getCountry());
        assertEquals(46.8, found.get(0).getLatitude());
        assertEquals("", found.get(1).getRegion());
        assertEquals(-73.1, found.get(1).getLongitude());
    }

    @Test
    void currentWeatherUsesCoordinatesAndReturnsCoreData() throws Exception {
        AtomicReference<String> query = new AtomicReference<>();
        server.createContext("/forecast", exchange -> {
            query.set(exchange.getRequestURI().getQuery());
            reply(exchange, 200, "{\"current\":{\"weather_code\":86,\"temperature_2m\":-4.5}}");
        });
        WeatherReading weather = gateway.currentWeather(new WeatherCity("Québec", "", "Canada", 46.8, -71.2));
        assertEquals(Condition.SNOW, weather.getCondition());
        assertEquals(-4.5, weather.getCelsius());
        assertTrue(query.get().contains("latitude=46.8&longitude=-71.2"));
        assertTrue(query.get().contains("current=weather_code,temperature_2m"));
    }

    @Test
    void noResultsObjectMeansNoMatch() throws Exception {
        server.createContext("/search", exchange -> reply(exchange, 200, "{\"generationtime_ms\":0.12}"));
        assertTrue(gateway.findCities("Not a city").isEmpty());
    }

    @Test
    void httpErrorAndMalformedJsonAreDistinctFromNoMatch() {
        server.createContext("/search", exchange -> reply(exchange, 503, "{\"error\":true}"));
        server.createContext("/forecast", exchange -> reply(exchange, 200, "{invalid:json}"));
        assertThrows(WeatherGateway.Failure.class, () -> gateway.findCities("Toronto"));
        assertThrows(WeatherGateway.Failure.class,
                () -> gateway.currentWeather(new WeatherCity("Toronto", "", "Canada", 43.7, -79.4)));
    }

    @Test
    void missingOrNonNumericWeatherCodeIsNotACondition() {
        server.createContext("/forecast", exchange -> reply(exchange, 200,
                "{\"current\":{\"weather_code\":\"4\",\"temperature_2m\":0}}"));
        assertThrows(WeatherGateway.Failure.class,
                () -> gateway.currentWeather(new WeatherCity("Toronto", "", "Canada", 43.7, -79.4)));
    }

    @ParameterizedTest
    @CsvSource({"0,CLEAR", "2,CLOUDY", "48,FOG", "57,RAIN", "81,RAIN", "85,SNOW",
            "96,THUNDERSTORM", "999,UNKNOWN"})
    void classifiesDocumentedWeatherCodes(int code, Condition condition) {
        assertEquals(condition, OpenMeteoWeatherGateway.conditionFor(code));
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] payload = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(status, payload.length);
        try (var response = exchange.getResponseBody()) {
            response.write(payload);
        }
    }
}
