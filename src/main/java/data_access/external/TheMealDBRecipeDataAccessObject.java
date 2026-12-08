package data_access.external;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface;

/** Searches TheMealDB and maps meal records into recipe matches and details. */
public final class TheMealDBRecipeDataAccessObject implements RecipeSearchDataAccessInterface {
    private static final int MAX_SEARCH_TERMS = 6;
    private static final int MAX_LOOKUPS = 3;
    private final String baseUrl;
    private final ResponseBody responseBody;

    @FunctionalInterface
    interface ResponseBody {
        String get(URI uri) throws IOException, InterruptedException;
    }

    public TheMealDBRecipeDataAccessObject(String apiKey) {
        this(apiKey, URI.create("https://www.themealdb.com/api/json/v1/"), httpResponseBody());
    }

    TheMealDBRecipeDataAccessObject(String apiKey, URI apiRoot, ResponseBody responseBody) {
        String key = apiKey == null || apiKey.isBlank() ? "1" : apiKey.strip();
        if (!key.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid TheMealDB API key format.");
        }
        baseUrl = apiRoot.resolve(key + "/").toString();
        this.responseBody = responseBody;
    }

    @Override
    public String source() {
        return "TheMealDB";
    }

    @Override
    public List<Match> findRecipes(List<String> terms)
            throws IOException, InterruptedException {
        List<Match> matches = new ArrayList<>();
        for (JsonObject meal : fetchRecipes(terms)) {
            List<Ingredient> ingredients = new ArrayList<>();
            for (int index = 1; index <= 20; index++) {
                String name = ApiJsonParser.text(meal, "strIngredient" + index);
                if (!name.isEmpty()) {
                    ingredients.add(new Ingredient(name, ApiJsonParser.text(meal, "strMeasure" + index), null));
                }
            }
            matches.add(new Match(
                    ApiJsonParser.text(meal, "idMeal"),
                    ApiJsonParser.text(meal, "strMeal"),
                    0,
                    List.of(),
                    ingredients,
                    ApiJsonParser.text(meal, "strInstructions")));
        }
        return matches;
    }

    private List<JsonObject> fetchRecipes(List<String> terms)
            throws IOException, InterruptedException {
        Map<String, JsonObject> meals = new LinkedHashMap<>();
        Map<String, Integer> ingredientMatches = new LinkedHashMap<>();
        for (String term : terms.subList(0, Math.min(terms.size(), MAX_SEARCH_TERMS))) {
            JsonArray filtered = request("filter.php?i=", term.replace(' ', '_'));

            for (JsonElement entry : filtered) {
                String id = ApiJsonParser.text(entry.getAsJsonObject(), "idMeal");
                if (!id.isEmpty()) {
                    ingredientMatches.merge(id, 1, Integer::sum);
                }
            }

            if (filtered.isEmpty()) {
                JsonArray named = request("search.php?s=", term);
                for (JsonElement entry : named) {
                    JsonObject meal = entry.getAsJsonObject();
                    String id = ApiJsonParser.text(meal, "idMeal");
                    if (!id.isEmpty()) {
                        meals.putIfAbsent(id, meal);
                    }
                }
            }
        }

        List<String> lookupIds = new ArrayList<>();
        ingredientMatches.entrySet().stream()
                .filter(entry -> !meals.containsKey(entry.getKey()))
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(MAX_LOOKUPS)
                .forEach(entry -> lookupIds.add(entry.getKey()));
        for (String id : lookupIds) {
            JsonArray details = request("lookup.php?i=", id);
            if (!details.isEmpty()) {
                meals.put(id, details.get(0).getAsJsonObject());
            }
        }
        return new ArrayList<>(meals.values());
    }

    private JsonArray request(String path, String value)
            throws IOException, InterruptedException {
        URI uri = URI.create(baseUrl + path + URLEncoder.encode(value, StandardCharsets.UTF_8));
        JsonObject response = ApiJsonParser.requireObject(ApiJsonParser.parse(responseBody.get(uri), source()), source());
        JsonArray meals = new JsonArray();
        for (JsonElement meal : ApiJsonParser.array(response, "meals")) {
            if (meal.isJsonObject()) {
                meals.add(meal);
            }
        }
        return meals;
    }

    private static ResponseBody httpResponseBody() {
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4)).build();
        return uri -> {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("TheMealDB returned HTTP " + response.statusCode());
            }
            return response.body();
        };
    }
}
