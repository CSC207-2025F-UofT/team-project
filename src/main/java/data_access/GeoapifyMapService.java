package data_access;

import entity.Location;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.search_location.MapService;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * Looks up places with the Geoapify Geocoding API and draws maps with the Geoapify Static Maps API.
 *
 * <p>Docs: https://apidocs.geoapify.com/docs/geocoding/ and https://apidocs.geoapify.com/docs/maps/static/
 */
public class GeoapifyMapService implements MapService {
    private static final String GEOCODE_URL = "https://api.geoapify.com/v1/geocode/search";
    private static final String STATIC_MAP_URL = "https://maps.geoapify.com/v1/staticmap";
    private static final int MAP_WIDTH = 400;
    private static final int MAP_HEIGHT = 220;
    private static final int MAP_ZOOM = 14;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String apiKey;
    private final HttpClient httpClient;

    /**
     * Creates the service.
     * @param apiKey the Geoapify API key, or null if none is set (the service is then unavailable)
     */
    public GeoapifyMapService(String apiKey) {
        this.apiKey = apiKey;
        this.httpClient = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    }

    @Override
    public boolean isAvailable() {
        return apiKey != null && !apiKey.isBlank();
    }

    @Override
    public Location findPlace(String query) throws IOException {
        requireKey();
        String url = GEOCODE_URL
                + "?text=" + encode(query)
                + "&limit=1&format=json"
                + "&apiKey=" + encode(apiKey);
        byte[] body = get(url);
        return parsePlace(new String(body, StandardCharsets.UTF_8));
    }

    @Override
    public byte[] getMapImage(Location location) throws IOException {
        requireKey();
        String lonLat = String.format(Locale.ROOT, "lonlat:%.6f,%.6f", location.getLongitude(), location.getLatitude());
        String url = STATIC_MAP_URL
                + "?style=osm-bright&format=png"
                + "&width=" + MAP_WIDTH + "&height=" + MAP_HEIGHT + "&zoom=" + MAP_ZOOM
                + "&center=" + encode(lonLat)
                + "&marker=" + encode(lonLat + ";color:#d33f3f;size:medium")
                + "&apiKey=" + encode(apiKey);
        return get(url);
    }

    /**
     * Reads the first result of a Geocoding API response (format=json).
     * @param json the response body
     * @return the place, or null if there were no results
     * @throws IOException if the response is not in the expected format
     */
    static Location parsePlace(String json) throws IOException {
        try {
            JSONArray results = new JSONObject(json).getJSONArray("results");
            if (results.isEmpty()) {
                return null;
            }
            JSONObject first = results.getJSONObject(0);
            return new Location(first.getString("formatted"), first.getDouble("lat"), first.getDouble("lon"));
        }
        catch (JSONException | IllegalArgumentException e) {
            throw new IOException("Unexpected response from Geoapify", e);
        }
    }

    private void requireKey() throws IOException {
        if (!isAvailable()) {
            throw new IOException("No Geoapify API key is set.");
        }
    }

    private byte[] get(String url) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(TIMEOUT).GET().build();
        HttpResponse<byte[]> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Request to Geoapify was interrupted", e);
        }
        // Don't include the URL in the message: it contains the API key.
        if (response.statusCode() != 200) {
            throw new IOException("Geoapify returned HTTP " + response.statusCode());
        }
        return response.body();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
