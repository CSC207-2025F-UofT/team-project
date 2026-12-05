package data_access;

import entities.Dish;
import entities.DishFactory;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.discover_dishes.ApiAccessBoundary;
import use_case.discover_dishes.ApiException;

/** Retrieves recipes from TheMealDB and resolves their countries using the bundled mapping. */
public class TheMealDbClient implements ApiAccessBoundary {
    private static final URI API_BASE = URI.create("https://www.themealdb.com/api/json/v1/1/");
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

    private final HttpClient client = HttpClient.newHttpClient();
    private final DishFactory dishFactory = new DishFactory();
    private final CountryMapping countries;
    private final URI baseUri;

    /**
     * Creates a recipe client using the supplied country mapping.
     *
     * @param countries country mapping used to interpret recipe data
     */
    public TheMealDbClient(CountryMapping countries) {
        this(countries, API_BASE);
    }

    /**
     * Creates a recipe client targeting the specified service URI.
     *
     * @param countries country mapping used to interpret recipe data
     * @param baseUri base URI against which recipe requests are resolved
     */
    TheMealDbClient(CountryMapping countries, URI baseUri) {
        this.countries = countries;
        this.baseUri = baseUri;
    }

    /**
     * Searches for recipes by dish name or country code.
     *
     * @param target dish name or country code, according to search mode
     * @param isSearchByDish true for a dish-name query, false for a country-code query
     * @return matching recipes, or an empty array for no matches
     * @throws ApiException if the recipe service fails or returns invalid data
     */
    @Override
    public Dish[] getDish(String target, Boolean isSearchByDish) {
        List<Dish> dishes = new ArrayList<>();
        try {
            if (isSearchByDish) {
                addDishes(dishes, requestMeals("search.php?s=", target), null);
            } else {
                String countryName = countries.countryNameFor(target);
                if (countryName != null) {
                    JSONArray matches = requestMeals("filter.php?a=", countryName);
                    for (int i = 0; i < matches.length(); i++) {
                        String id = matches.getJSONObject(i).getString("idMeal");
                        addDishes(dishes, requestMeals("lookup.php?i=", id), target);
                    }
                }
            }
        } catch (JSONException ex) {
            throw new ApiException("Invalid TheMealDB response", ex);
        }
        return dishes.toArray(new Dish[0]);
    }

    /**
     * Appends recipes whose country can be resolved and matches any requested country filter.
     *
     * @param dishes destination for matching recipes
     * @param meals recipe records returned by TheMealDB
     * @param requestedCountryCode country to retain, or null to accept any mapped country
     */
    private void addDishes(List<Dish> dishes, JSONArray meals, String requestedCountryCode) {
        for (int i = 0; i < meals.length(); i++) {
            JSONObject meal = meals.getJSONObject(i);
            String countryCode =
                    countries.countryCodeFor(
                            meal.optString("strCountry"), meal.optString("strArea"));
            if (countryCode != null
                    && (requestedCountryCode == null || requestedCountryCode.equals(countryCode))) {
                dishes.add(
                        dishFactory.create(
                                meal.getString("idMeal"),
                                meal.getString("strMeal"),
                                countryCode,
                                meal.optString("strCategory", null),
                                meal.optString("strMealThumb", null),
                                meal.optString("strInstructions", null),
                                false));
            }
        }
    }

    /**
     * Fetches the meal array for one TheMealDB request.
     *
     * @param endpoint relative service endpoint including the query parameter prefix
     * @param value search text or recipe ID to encode for the request
     * @return the returned meals, or an empty array for a null meal list
     * @throws ApiException if the request fails or is interrupted
     */
    private JSONArray requestMeals(String endpoint, String value) {
        URI uri = baseUri.resolve(endpoint + URLEncoder.encode(value, StandardCharsets.UTF_8));
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(REQUEST_TIMEOUT).GET().build();
        try {
            HttpResponse<String> response =
                    client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("TheMealDB returned HTTP " + response.statusCode());
            }
            JSONObject body = new JSONObject(response.body());
            return body.isNull("meals") ? new JSONArray() : body.getJSONArray("meals");
        } catch (IOException ex) {
            throw new ApiException("TheMealDB request failed", ex);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApiException("TheMealDB request interrupted", ex);
        }
    }
}
