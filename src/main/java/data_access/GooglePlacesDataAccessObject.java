package data_access;

import entity.RecommendedActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import use_case.activity_recommendation.PlacesGateway;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GooglePlacesDataAccessObject
        implements PlacesGateway {

    private static final String API_URL =
            "https://places.googleapis.com/v1/places:searchText";

    private static final String FIELD_MASK =
            "places.id,"
                    + "places.displayName,"
                    + "places.formattedAddress,"
                    + "places.primaryTypeDisplayName,"
                    + "places.rating,"
                    + "places.userRatingCount,"
                    + "places.photos";

    private final HttpClient client;
    private final String apiKey;

    public GooglePlacesDataAccessObject() {
        this(System.getenv("GOOGLE_PLACES_API_KEY"));
    }

    public GooglePlacesDataAccessObject(String apiKey) {

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalStateException(
                    "GOOGLE_PLACES_API_KEY is missing.");
        }

        this.apiKey = apiKey.trim();

        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override

    public List<RecommendedActivity> searchActivities(
            String destination) {

        return searchActivities(
                destination, "popular attractions");
    }

    @Override
    public List<RecommendedActivity> searchActivities(
            String destination, String searchTerm) {


        if (destination == null
                || destination.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Destination cannot be empty.");
        }



        String term = searchTerm == null
                || searchTerm.trim().isEmpty()
                ? "popular attractions"
                : searchTerm.trim();

        if (term.length() > 100) {
            throw new IllegalArgumentException(
                    "Search query is too long.");
        }

        JSONObject body = new JSONObject();

        body.put(
                "textQuery",
                term + " in " + destination.trim());

        if ("top rated attractions".equalsIgnoreCase(term)) {
            body.put("minRating", 4.5);
        }


        body.put("languageCode", "en");
        body.put("pageSize", 10);

        System.out.println(
                "[PHOTO CHECK] Requested fields: " + FIELD_MASK);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("X-Goog-Api-Key", apiKey)
                .header("X-Goog-FieldMask", FIELD_MASK)
                .POST(HttpRequest.BodyPublishers.ofString(
                        body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString());


            if (response.statusCode() != 200) {

                System.err.println(
                        "Google Places HTTP Status: "
                                + response.statusCode());

                System.err.println(
                        "Google Places Error Response: "
                                + response.body());

                throw new IllegalStateException(
                        "Google Places API returned HTTP "
                                + response.statusCode());
            }


            JSONObject json =
                    new JSONObject(response.body());


            JSONArray debugPlaces = json.optJSONArray("places");

            if (debugPlaces != null && !debugPlaces.isEmpty()) {
                JSONObject firstPlace = debugPlaces.getJSONObject(0);

                System.out.println(
                        "[PHOTO CHECK] First place fields: "
                                + firstPlace.keySet());
            }


            JSONArray places =
                    json.optJSONArray("places");

            List<RecommendedActivity> results =
                    new ArrayList<>();

            if (places == null) {
                return results;
            }

            for (int i = 0; i < places.length(); i++) {

                JSONObject place =
                        places.getJSONObject(i);

                String id = place.optString("id", "");

                JSONObject displayName =
                        place.optJSONObject("displayName");

                String name = displayName == null
                        ? ""
                        : displayName.optString("text", "");

                if (id.isEmpty() || name.isEmpty()) {
                    continue;
                }

                String address = place.optString(
                        "formattedAddress", "");

                JSONObject type =
                        place.optJSONObject(
                                "primaryTypeDisplayName");

                String category = type == null
                        ? "Sightseeing"
                        : type.optString(
                        "text", "Sightseeing");

                double rating =
                        place.optDouble("rating", 0);

                int reviewCount =
                        place.optInt("userRatingCount", 0);


                String photoName = "";
                String photoAuthor = "";
                String photoAuthorUri = "";

                JSONArray photos = place.optJSONArray("photos");


                System.out.println(
                        "[PHOTO API] " + name
                                + " | photos field exists: "
                                + place.has("photos")
                                + " | photo count: "
                                + (photos == null ? 0 : photos.length())
                );

                if (photos != null && photos.length() > 0) {
                    JSONObject photo = photos.getJSONObject(0);
                    photoName = photo.optString("name", "");


                    System.out.println(
                            "[Photo Debug] " + name
                                    + " | hasPhoto="
                                    + !photoName.isEmpty());


                    JSONArray authors =
                            photo.optJSONArray("authorAttributions");

                    if (authors != null && authors.length() > 0) {
                        JSONObject author = authors.getJSONObject(0);

                        photoAuthor = author.optString("displayName", "");
                        photoAuthorUri = author.optString("uri", "");
                    }
                }


                String description =
                        "Explore " + name
                                + " during your trip. "
                                + "Category: " + category
                                + ". Location: " + address;


                results.add(new RecommendedActivity(
                        id,
                        name,
                        address,
                        category,
                        description,
                        rating,
                        reviewCount,
                        photoName,
                        photoAuthor,
                        photoAuthorUri
                ));

            }

            results.sort(
                    Comparator.comparingInt(
                                    RecommendedActivity
                                            ::getRecommendationScore)
                            .reversed());

            return results;

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Places search interrupted.", e);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to connect to Google Places.", e);
        }
    }
}
