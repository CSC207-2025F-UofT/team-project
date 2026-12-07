package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import entity.WeatherData;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class CachingWeatherDataTest {
  @Test
  void repeatedLocationUsesCachedResponse() {
    AtomicInteger calls = new AtomicInteger();
    WeatherData expected = new WeatherData(10, "Clear");
    CachingWeatherData cache = new CachingWeatherData((zip, country) -> {
      calls.incrementAndGet();
      return expected;
    });
    assertSame(expected, cache.getWeather("M5S1A1", "CA"));
    assertSame(expected, cache.getWeather("M5S1A1", "CA"));
    assertEquals(1, calls.get());
  }

  @Test
  void differentZipOrCountryTriggersNewFetch() {
    AtomicInteger calls = new AtomicInteger();
    CachingWeatherData cache = new CachingWeatherData((zip, country) ->
        new WeatherData(calls.incrementAndGet(), "Clear"));
    cache.getWeather("12345", "US");
    cache.getWeather("54321", "US");
    cache.getWeather("54321", "CA");
    assertEquals(3, calls.get());
  }

  @Test
  void failedResponseIsNotCached() {
    AtomicInteger calls = new AtomicInteger();
    WeatherData expected = new WeatherData(10, "Clear");
    CachingWeatherData cache = new CachingWeatherData((zip, country) ->
        calls.incrementAndGet() == 1 ? null : expected);
    assertNull(cache.getWeather("M5S1A1", "CA"));
    assertSame(expected, cache.getWeather("M5S1A1", "CA"));
    assertSame(expected, cache.getWeather("M5S1A1", "CA"));
    assertEquals(2, calls.get());
  }
}
