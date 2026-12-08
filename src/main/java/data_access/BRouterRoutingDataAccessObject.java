package data_access;

import entity.Geolocation;
import entity.GeolocationPoint;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.find_path.RoutingDataAccessInterface;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// Walking routes from the public BRouter server (https://brouter.de) using its hiking profile; no API key needed.
public class BRouterRoutingDataAccessObject implements RoutingDataAccessInterface {

    private static final String ROUTE_URL =
            "https://brouter.de/brouter?profile=hiking-mountain&alternativeidx=0&format=geojson&lonlats=";
    private static final String USER_AGENT = "CSC207-StravaClone/1.0 (University of Toronto course project)";

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public Optional<List<GeolocationPoint>> findPath(List<Geolocation> waypoints, Instant departure) {
        final String lonLats = waypoints.stream()
                .map(point -> point.getLongitude() + "," + point.getLatitude())
                .collect(Collectors.joining("|"));
        final HttpRequest request = HttpRequest.newBuilder(
                        URI.create(ROUTE_URL + URLEncoder.encode(lonLats, StandardCharsets.UTF_8)))
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(20))
                .build();
        try {
            final HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return Optional.empty();
            }
            return Optional.of(pathIn(new JSONObject(response.body()), departure));
        }
        catch (IOException | JSONException e) {
            return Optional.empty();
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        }
    }

    // BRouter returns GeoJSON: coordinates are [longitude, latitude, elevation], and "times" holds the seconds
    // from the start to each of those points.
    private static List<GeolocationPoint> pathIn(JSONObject geoJson, Instant departure) {
        final JSONObject feature = geoJson.getJSONArray("features").getJSONObject(0);
        final JSONArray coordinates = feature.getJSONObject("geometry").getJSONArray("coordinates");
        final JSONArray secondsFromStart = feature.getJSONObject("properties").getJSONArray("times");

        final List<GeolocationPoint> path = new ArrayList<>();
        for (int i = 0; i < coordinates.length(); i++) {
            final JSONArray point = coordinates.getJSONArray(i);
            path.add(new GeolocationPoint(new Geolocation(point.getDouble(1), point.getDouble(0)),
                    departure.plusMillis(Math.round(secondsFromStart.getDouble(i) * 1000))));
        }
        return path;
    }
}
