package data_access;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import org.junit.jupiter.api.Test;

/** Integration tests for the OpenRouteService distance calculator. */
public class OpenRouteServiceDistanceCalculatorTest {

  @Test
  public void testWalkingDistance() {
    String apiKey = System.getenv("ORS_API_KEY");

    assumeTrue(
        apiKey != null && !apiKey.isBlank(),
        "ORS_API_KEY is not configured; skipping external API test.");

    OpenRouteServiceDistanceCalculator calculator =
        new OpenRouteServiceDistanceCalculator();

    double distance = calculator.calculateDistance(
        43.6596, -79.3977,
        43.6644, -79.3995
    );

    assertTrue(distance >= 500 && distance <= 900);
  }
}