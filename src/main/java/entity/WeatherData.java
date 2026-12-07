package entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents weather conditions, temperature, and suitable clothing warmth levels.
 */
public class WeatherData {
  private final ArrayList<String> conditions = new ArrayList<>(
      Arrays.asList("Thunderstorm", "Drizzle", "Rain", "Snow",
          "Mist", "Smoke", "Haze", "Dust", "Fog", "Sand", "Ash",
          "Squall", "Tornado", "Clear", "Clouds"));

  private final double temperature;
  private final String condition;
  private final List<Integer> warmthLevels;

  /**
   * Creates weather data and calculates suitable clothing warmth levels.
   *
   * @param temperature the temperature in degrees Celsius
   * @param condition the current weather condition
   */
  public WeatherData(double temperature, String condition) {
    this.temperature = temperature;
    this.condition = condition;
    int roundedTemp = Math.toIntExact(Math.round(temperature));
    if (roundedTemp > 30) {
      this.warmthLevels = List.of(10);
    } else if (roundedTemp < -10) {
      this.warmthLevels = List.of(-10);
    } else {
      if (roundedTemp % 2 != 0) {
        roundedTemp += 1;
      }
      int level = roundedTemp / 2 - 5;
      this.warmthLevels = List.of(level, level + 2);
    }
  }

  public double getTemperature() {
    return this.temperature;
  }

  public String getCondition() {
    return this.condition;
  }

  public List<Integer> getWarmthLevels() {
    return this.warmthLevels;
  }

  public ArrayList<String> getAllConditions() {
    return this.conditions;
  }

}
