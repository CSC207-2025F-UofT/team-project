package data_access;

import entities.Restaurant;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.find_restaurants.Coordinates;
import use_case.find_restaurants.GatewayException;
import use_case.find_restaurants.PlacesGateway;

/** Finds restaurants near a point using OpenStreetMap's Overpass service. */
public class OverpassPlacesGateway implements PlacesGateway {
    private static final String URL = "https://overpass-api.de/api/interpreter";
    private static final String USER_AGENT = "FoodPassport-CSC207/1.0";

    private final HttpClient client = HttpClient.newHttpClient();

    @Override
    public List<Restaurant> findNearby(Coordinates center, double radiusKm, Set<String> cuisineTags)
            throws GatewayException {
        try {
            final String query = buildQuery(center, radiusKm, cuisineTags);
            final HttpRequest request =
                    HttpRequest.newBuilder()
                            .uri(URI.create(URL))
                            .header("User-Agent", USER_AGENT)
                            .header("Content-Type", "application/x-www-form-urlencoded")
                            .timeout(Duration.ofSeconds(60))
                            .POST(
                                    HttpRequest.BodyPublishers.ofString(
                                            "data="
                                                    + URLEncoder.encode(
                                                            query, StandardCharsets.UTF_8)))
                            .build();
            final HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());

            final int status = response.statusCode();
            if (status == 429 || status == 503 || status == 504) {
                throw new GatewayException(
                        GatewayException.Reason.SERVER_BUSY,
                        "Overpass busy, status " + status,
                        null);
            }
            if (status != 200) {
                throw new GatewayException("Overpass returned status " + status, null);
            }
            return parse(response.body(), cuisineTags);
        } catch (HttpTimeoutException ex) {
            throw new GatewayException(
                    GatewayException.Reason.TIMEOUT, "Restaurant search timed out", ex);
        } catch (IOException | RuntimeException ex) {
            throw new GatewayException("Restaurant search failed", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new GatewayException("Restaurant search interrupted", ex);
        }
    }

    private String buildQuery(Coordinates center, double radiusKm, Set<String> cuisineTags) {
        final String regex = "(^|;)[ ]*(" + String.join("|", cuisineTags) + ")[ ]*(;|$)";
        return String.format(
                Locale.US,
                "[out:json][timeout:55];"
                        + "nwr[\"amenity\"=\"restaurant\"][\"cuisine\"~\"%s\"](around:%d,%f,%f);"
                        + "out center tags;",
                regex,
                (int) (radiusKm * 1000),
                center.latitude(),
                center.longitude());
    }

    private List<Restaurant> parse(String body, Set<String> cuisineTags) throws GatewayException {
        final JSONObject json = new JSONObject(body);

        // Overpass can answer 200 OK with no elements and a "remark" explaining a runtime error
        final String remark = json.optString("remark", "");
        if (isTimeoutRemark(remark)) {
            throw new GatewayException(
                    GatewayException.Reason.TIMEOUT, "Overpass query timed out: " + remark, null);
        }

        final Set<String> wantedCuisines = new HashSet<>();
        for (String tag : cuisineTags) {
            wantedCuisines.add(tag.trim().toLowerCase());
        }
        final JSONArray elements = new JSONObject(body).getJSONArray("elements");
        final List<Restaurant> restaurants = new ArrayList<>();
        for (int i = 0; i < elements.length(); i++) {
            final JSONObject element = elements.getJSONObject(i);
            final JSONObject tags = element.optJSONObject("tags");
            if (tags == null || !tags.has("name")) {
                continue;
            }
            final List<String> cuisines =
                    matchingTags(tags.optString("cuisine", ""), wantedCuisines);
            if (cuisines.isEmpty()) {
                continue;
            }
            final double lat =
                    element.has("lat")
                            ? element.getDouble("lat")
                            : element.getJSONObject("center").getDouble("lat");
            final double lon =
                    element.has("lon")
                            ? element.getDouble("lon")
                            : element.getJSONObject("center").getDouble("lon");
            restaurants.add(
                    new Restaurant(tags.getString("name"), lat, lon, cuisines, buildAddress(tags)));
        }
        return restaurants;
    }

    private static boolean isTimeoutRemark(String remark) {
        final String lower = remark.toLowerCase(Locale.ROOT);
        return lower.contains("timed out") || lower.contains("timeout");
    }

    private String buildAddress(JSONObject tags) {
        final String number = tags.optString("addr:housenumber", "");
        final String street = tags.optString("addr:street", "");
        final String address = (number + " " + street).trim();
        return address.isEmpty() ? "Address not listed" : address;
    }

    private static List<String> matchingTags(String cuisineValue, Set<String> wanted) {
        final List<String> matches = new ArrayList<>();
        for (String part : cuisineValue.split(";")) {
            final String tag = part.trim().toLowerCase();
            if (wanted.contains(tag)) {
                matches.add(tag);
            }
        }
        return matches;
    }
}
