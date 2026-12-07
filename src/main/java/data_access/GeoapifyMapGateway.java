package data_access;

import entity.Location;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.journal.MapGateway;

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
 * Docs: https://apidocs.geoapify.com/docs/geocoding/ and https://apidocs.geoapify.com/docs/maps/static/
 */
public class GeoapifyMapGateway implements MapGateway {

    private static final String GEOCODE_URL = "https://api.geoapify.com/v1/geocode/search";
    private static final String STATIC_MAP_URL = "https://maps.geoapify.com/v1/staticmap";
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final String apiKey;
    private final String geocodeUrl;
    private final String staticMapUrl;
    private final HttpClient httpClient =
            HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    // apiKey may be null; searches then fail with a message saying so.
    public GeoapifyMapGateway(String apiKey) {
        this(apiKey, GEOCODE_URL, STATIC_MAP_URL);
    }

    GeoapifyMapGateway(String apiKey, String geocodeUrl, String staticMapUrl) {
        this.apiKey = apiKey;
        this.geocodeUrl = geocodeUrl;
        this.staticMapUrl = staticMapUrl;
    }

    @Override
    public Location findPlace(String query) throws IOException {
        String url = geocodeUrl
                + "?text=" + encode(query)
                + "&limit=1&format=json"
                + "&apiKey=" + encode(requireKey());

        return parsePlace(new String(get(url), StandardCharsets.UTF_8));
    }

    @Override
    public byte[] getMapImage(Location location) throws IOException {
        String lonLat = String.format(Locale.ROOT, "lonlat:%.6f,%.6f",
                location.getLongitude(), location.getLatitude());

        String url = staticMapUrl
                + "?style=osm-bright&format=png&width=400&height=220&zoom=14"
                + "&center=" + encode(lonLat)
                + "&marker=" + encode(lonLat + ";color:#d33f3f;size:medium")
                + "&apiKey=" + encode(requireKey());

        return get(url);
    }

    // Reads the first result of a Geocoding API response, or returns null if there were none.
    static Location parsePlace(String json) throws IOException {
        try {
            JSONArray results = new JSONObject(json).getJSONArray("results");

            if (results.isEmpty()) {
                return null;
            }

            JSONObject first = results.getJSONObject(0);
            return new Location(
                    first.getString("formatted"),
                    first.getDouble("lat"),
                    first.getDouble("lon"));

        } catch (JSONException | IllegalArgumentException e) {
            throw new IOException("The map service sent an unexpected reply.", e);
        }
    }

    private String requireKey() throws IOException {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IOException(
                    "Location search is unavailable: no Geoapify API key is set.");
        }
        return apiKey.trim();
    }

    private byte[] get(String url) throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT).GET().build();

        HttpResponse<byte[]> response;

        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
        } catch (IOException e) {
            throw new IOException("Could not reach the map service.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Could not reach the map service.", e);
        }

        // Don't put the URL in the message: it contains the API key.
        if (response.statusCode() != 200) {
            throw new IOException(
                    "The map service returned an error (HTTP " + response.statusCode() + ").");
        }

        return response.body();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
