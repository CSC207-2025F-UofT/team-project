package data_access;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.Optional;
import org.json.JSONObject;
import use_case.find_restaurants.Coordinates;
import use_case.find_restaurants.GatewayException;
import use_case.find_restaurants.LocationGateway;

/** Approximates the user's location from their IP address (city-level accuracy). */
public class IpLocationGateway implements LocationGateway {
    private static final String URL =
            "http://ip-api.com/json/?fields=status,lat,lon,city,regionName,country";

    private final HttpClient client =
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    public Optional<Coordinates> locate() throws GatewayException {
        final HttpRequest request =
                HttpRequest.newBuilder(URI.create(URL))
                        .timeout(Duration.ofSeconds(8))
                        .header("User-Agent", "FoodPassport-CSC207")
                        .GET()
                        .build();
        try {
            final HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 429) {
                throw new GatewayException(
                        GatewayException.Reason.SERVER_BUSY, "Rate limited", null);
            }
            if (response.statusCode() != 200) {
                throw new GatewayException("HTTP " + response.statusCode(), null);
            }
            final JSONObject json = new JSONObject(response.body());
            if (!"success".equals(json.optString("status"))) {
                return Optional.empty();
            }
            final String city = json.optString("city", "");
            final String region = json.optString("regionName", "");
            final String country = json.optString("country", "");
            final StringBuilder name = new StringBuilder();
            for (String part : new String[] {city, region, country}) {
                if (!part.isBlank()) {
                    if (name.length() > 0) {
                        name.append(", ");
                    }
                    name.append(part);
                }
            }
            name.append(" (approximate)");
            return Optional.of(
                    new Coordinates(json.getDouble("lat"), json.getDouble("lon"), name.toString()));
        } catch (HttpTimeoutException e) {
            throw new GatewayException(GatewayException.Reason.TIMEOUT, "Timed out", e);
        } catch (IOException | RuntimeException e) {
            throw new GatewayException("Location lookup failed", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GatewayException("Interrupted", e);
        }
    }
}
