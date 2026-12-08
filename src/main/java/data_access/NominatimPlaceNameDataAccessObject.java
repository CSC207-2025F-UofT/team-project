package data_access;

import org.json.JSONException;
import org.json.JSONObject;
import use_case.look_up_place_name.PlaceNameDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.stream.Stream;

// Reverse geocoding with OpenStreetMap's Nominatim (no API key; usage policy: identify the app, max 1 request/second).
public class NominatimPlaceNameDataAccessObject implements PlaceNameDataAccessInterface {

    private static final String REVERSE_URL =
            "https://nominatim.openstreetmap.org/reverse?format=jsonv2&zoom=18&accept-language=en";
    private static final String USER_AGENT = "CSC207-StravaClone/1.0 (University of Toronto course project)";
    private static final long MILLIS_BETWEEN_REQUESTS = 1000;

    private final HttpClient client = HttpClient.newHttpClient();
    private long lastRequestTime;

    @Override
    public synchronized Optional<String> findPlaceName(double latitude, double longitude) {
        final HttpRequest request = HttpRequest.newBuilder(
                        URI.create(REVERSE_URL + "&lat=" + latitude + "&lon=" + longitude))
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            waitForRateLimit();
            final String body = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            return placeNameIn(new JSONObject(body));
        }
        catch (IOException | JSONException e) {
            return Optional.empty();
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    // The most specific name available: a named place, else the road, else the first part of the address.
    private static Optional<String> placeNameIn(JSONObject result) {
        final JSONObject address = result.optJSONObject("address", new JSONObject());
        return Stream.of(result.optString("name"), address.optString("road"),
                        result.optString("display_name").split(",")[0])
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .findFirst();
    }

    private void waitForRateLimit() throws InterruptedException {
        final long waitMillis = lastRequestTime + MILLIS_BETWEEN_REQUESTS - System.currentTimeMillis();
        if (waitMillis > 0) {
            Thread.sleep(waitMillis);
        }
        lastRequestTime = System.currentTimeMillis();
    }
}
