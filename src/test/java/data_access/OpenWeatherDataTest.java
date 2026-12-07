package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.WeatherData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.Test;

class OpenWeatherDataTest {
  private final OpenWeatherData weather = new OpenWeatherData();
  private final List<Request> requests = new ArrayList<>();

  // Intercept HTTP requests locally: no API key or internet required.
  private void fakeResponses(int geoCode, int weatherCode) {
    weather.client = new OkHttpClient.Builder().addInterceptor(chain -> {
      Request request = chain.request();
      requests.add(request);
      boolean geocoding = request.url().encodedPath().contains("/geo/");
      int code = geocoding ? geoCode : weatherCode;
      String body = geocoding ? "{\"lat\":43.65,\"lon\":-79.38}"
          : "{\"weather\":[{\"main\":\"Rain\"}],\"main\":{\"temp\":12.5}}";
      return new Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
          .code(code).message("Fake response")
          .body(ResponseBody.create(body, MediaType.get("application/json"))).build();
    }).build();
  }

  @Test
  void validZipFetchesAndParsesWeather() {
    fakeResponses(200, 200);
    WeatherData result = weather.getWeather("M5S1A1", "CA");
    assertNotNull(result);
    assertEquals(12.5, result.getTemperature());
    assertEquals("Rain", result.getCondition());
    assertTrue(weather.isValidCode);
    assertEquals(2, requests.size());
    assertEquals("M5S1A1,CA", requests.get(0).url().queryParameter("zip"));
    assertEquals("43.65", requests.get(1).url().queryParameter("lat"));
    assertEquals("-79.38", requests.get(1).url().queryParameter("lon"));
    assertEquals("metric", requests.get(1).url().queryParameter("units"));
  }

  @Test
  void invalidZipDoesNotRequestWeather() {
    fakeResponses(404, 200);
    assertNull(weather.getWeather("invalid", "CA"));
    assertFalse(weather.isValidCode);
    assertEquals(1, requests.size());
  }

  @Test
  void geocodeAuthorizationFailureReturnsNull() {
    fakeResponses(401, 200);
    assertNull(weather.getWeather("M5S1A1", "CA"));
    assertFalse(weather.isValidCode);
    assertEquals(1, requests.size());
  }

  @Test
  void coordinateLookupFailureReturnsNull() {
    fakeResponses(200, 404);
    assertNull(weather.fetchWeatherByCoordinates(43.65, -79.38));
  }

  @Test
  void weatherAuthorizationFailureReturnsNull() {
    fakeResponses(200, 401);
    assertNull(weather.fetchWeatherByCoordinates(43.65, -79.38));
  }

  @Test
  void validityChecksResetPreviousResult() {
    fakeResponses(200, 200);
    assertTrue(weather.isValidCode("M5S1A1", "CA"));
    fakeResponses(404, 200);
    assertFalse(weather.isValidCode("invalid", "CA"));
  }

  @Test
  void geocodeNetworkFailureReturnsNull() {
    weather.client = new OkHttpClient.Builder().addInterceptor(chain -> {
      throw new IOException("Simulated network error");
    }).build();
    assertNull(weather.getWeather("M5S1A1", "CA"));
  }

  @Test
  void weatherNetworkFailureReturnsNull() {
    weather.client = new OkHttpClient.Builder().addInterceptor(chain -> {
      throw new IOException("Simulated network error");
    }).build();
    assertNull(weather.fetchWeatherByCoordinates(43.65, -79.38));
  }
}
