package data_access.external;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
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
import java.util.stream.Collectors;
import use_case.food_bank.import_food.ExternalFoodDataAccessInterface;
import use_case.food_bank.import_food.ExternalFoodSearchResult;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.IngredientNutrition;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.Macros;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.NutritionLookup;

/**
 * USDA FoodData Central implementation of the external
 * food search data access interface.
 *
 * <p>Retrieves food information from USDA FoodData Central
 * using its REST API.</p>
 *
 * <p>Converts provider-specific JSON responses into
 * {@link ExternalFoodSearchResult} objects, ensuring that
 * nutritional values are expressed per 100 grams.</p>
 *
 * <p>Foods without complete and valid nutritional data
 * are excluded from the returned results. Missing nutrient
 * values are never automatically interpreted as zero.</p>
 *
 * <p>This class belongs to the data access layer and
 * implements an interface defined by the use-case layer,
 * following the Dependency Inversion Principle.</p>
 */
public final class USDAFoodDataAccessObject
        implements ExternalFoodDataAccessInterface, NutritionLookup {

    /** USDA FoodData Central search endpoint. */
    private static final String SEARCH_ENDPOINT =
            "https://api.nal.usda.gov/fdc/v1/foods/search";

    /** Maximum number of matching foods requested. */
    private static final int PAGE_SIZE = 25;

    /** HTTP request timeout. */
    private static final Duration REQUEST_TIMEOUT =
            Duration.ofSeconds(15);

    /** FDC nutrient identifier for protein. */
    private static final int PROTEIN_ID = 1003;

    /** FDC nutrient identifier for fat. */
    private static final int FAT_ID = 1004;

    /** FDC nutrient identifier for carbohydrates. */
    private static final int CARBS_ID = 1005;

    /** FDC nutrient identifier for energy in kilocalories. */
    private static final int ENERGY_ID = 1008;

    /** FDC identifier for metabolizable energy (Atwater general). */
    private static final int ENERGY_GENERAL_ID = 2047;

    /** FDC identifier for metabolizable energy (Atwater specific). */
    private static final int ENERGY_SPECIFIC_ID = 2048;

    /** HTTP client used for communicating with USDA. */
    private final HttpClient httpClient;

    /** API key used to authenticate USDA requests. */
    private final String apiKey;

    /** Endpoint used for food searches. */
    private final URI searchEndpoint;

    /**
     * Constructs the USDA data access implementation.
     *
     * <p>The API key should be loaded from an environment
     * variable rather than hard-coded into source code.</p>
     *
     * @param apiKey USDA FoodData Central API key
     * @throws IllegalArgumentException if the key is missing
     */
    public USDAFoodDataAccessObject(String apiKey) {
        this(apiKey, URI.create(SEARCH_ENDPOINT));
    }

    /**
     * Constructs a USDA client with a configurable endpoint.
     *
     * <p>This constructor supports testing against a local
     * HTTP server without making requests to USDA.</p>
     *
     * @param apiKey API key
     * @param searchEndpoint endpoint for food searches
     * @throws IllegalArgumentException if arguments are invalid
     */
    USDAFoodDataAccessObject(
            String apiKey,
            URI searchEndpoint) {

        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "USDA API key cannot be empty.");
        }

        if (searchEndpoint == null) {
            throw new IllegalArgumentException(
                    "USDA search endpoint cannot be null.");
        }

        this.apiKey = apiKey.trim();
        this.searchEndpoint = searchEndpoint;

        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
    }

    @Override
    public List<IngredientNutrition> searchNutrition(String ingredient) throws IOException, InterruptedException {
        return searchRecords(ingredient).stream()
                .map(record -> record.nutrition)
                .filter(reference -> reference.calories != null || reference.macros.protein != null
                        || reference.macros.carbs != null || reference.macros.fat != null)
                .collect(Collectors.toList());
    }

    /**
     * Searches USDA FoodData Central by food name.
     *
     * <p>Returns only foods with a valid identifier, name,
     * energy, protein, carbohydrates, and fat values.</p>
     *
     * <p>Uses Foundation, SR Legacy, and Survey foods,
     * whose nutrient quantities can be interpreted on
     * a per-100-gram basis.</p>
     *
     * @param query food name or search keywords
     * @return matching foods with complete nutritional data
     * @throws IOException if the request or response fails
     * @throws InterruptedException if the request is interrupted
     */
    @Override
    public List<ExternalFoodSearchResult> searchFoods(
            String query)
            throws IOException, InterruptedException {
        return searchRecords(query).stream()
                .filter(record -> record.nutrition.calories != null && record.nutrition.macros.isComplete())
                .map(FoodRecord::toSearchResult)
                .collect(Collectors.toList());
    }

    private List<FoodRecord> searchRecords(String query) throws IOException, InterruptedException {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search query cannot be empty.");
        }

        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("query", query.trim());
        requestBody.addProperty("pageSize", PAGE_SIZE);
        requestBody.addProperty("pageNumber", 1);

        JsonArray dataTypes = new JsonArray();
        dataTypes.add("Foundation");
        dataTypes.add("SR Legacy");
        dataTypes.add("Survey (FNDDS)");

        requestBody.add("dataType", dataTypes);

        String separator =
                searchEndpoint.getRawQuery() == null ? "?" : "&";

        String requestUrl = searchEndpoint.toString()
                + separator
                + "api_key="
                + URLEncoder.encode(
                apiKey,
                StandardCharsets.UTF_8);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(requestUrl))
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        requestBody.toString(),
                        StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response;

        try {
            response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(
                            StandardCharsets.UTF_8));
        }
        catch (IOException exception) {
            throw new IOException(
                    "Unable to connect to USDA FoodData Central.",
                    exception);
        }

        int statusCode = response.statusCode();

        if (statusCode == 429) {
            throw new IOException(
                    "USDA API rate limit exceeded.");
        }

        if (statusCode == 401 || statusCode == 403) {
            throw new IOException(
                    "USDA API authentication failed.");
        }

        if (statusCode != 200) {
            throw new IOException(
                    "USDA API returned HTTP " + statusCode + ".");
        }

        return parseSearchResults(response.body());
    }

    /**
     * Converts the USDA search response into application
     * search results.
     *
     * <p>The response must contain a foods array.
     * Malformed top-level responses are treated as failures,
     * while individual foods with incomplete nutrition
     * are skipped.</p>
     *
     * @param responseBody JSON response body
     * @return valid external food search results
     * @throws IOException if the response structure is invalid
     */
    private List<FoodRecord> parseSearchResults(
            String responseBody) throws IOException {

        try {
            JsonElement root = JsonParser.parseString(responseBody);

            if (!root.isJsonObject()) {
                throw new IOException(
                        "USDA returned an invalid JSON response.");
            }

            JsonObject response = root.getAsJsonObject();
            JsonElement foodsElement = response.get("foods");

            if (foodsElement == null
                    || !foodsElement.isJsonArray()) {

                throw new IOException(
                        "USDA response is missing the foods array.");
            }

            List<FoodRecord> results =
                    new ArrayList<>();

            for (JsonElement foodElement :
                    foodsElement.getAsJsonArray()) {

                if (!foodElement.isJsonObject()) {
                    continue;
                }

                FoodRecord food =
                        parseFood(foodElement.getAsJsonObject());

                if (food != null) {
                    results.add(food);
                }
            }

            return results;
        }
        catch (IOException exception) {
            throw exception;
        }
        catch (RuntimeException exception) {
            throw new IOException(
                    "Unable to process USDA food search results.",
                    exception);
        }
    }

    /** Retains partial nutrition for recipe correction while requiring complete data for imports. */
    private FoodRecord parseFood(JsonObject food) {

        try {
            String externalId = getString(food, "fdcId");
            String name = getString(food, "description");

            if (externalId == null || name == null) {
                return null;
            }

            JsonElement nutrientsElement =
                    food.get("foodNutrients");

            if (nutrientsElement == null
                    || !nutrientsElement.isJsonArray()) {
                return null;
            }

            JsonArray nutrients = nutrientsElement.getAsJsonArray();

            Double calories = getNutrient(
                    nutrients, ENERGY_ID, "kcal");

            // Some USDA records use newer energy identifiers.
            if (calories == null) {
                calories = getNutrient(
                        nutrients, ENERGY_GENERAL_ID, "kcal");
            }

            if (calories == null) {
                calories = getNutrient(
                        nutrients, ENERGY_SPECIFIC_ID, "kcal");
            }

            Double protein = getNutrient(
                    nutrients, PROTEIN_ID, "g");

            Double carbs = getNutrient(
                    nutrients, CARBS_ID, "g");

            Double fat = getNutrient(
                    nutrients, FAT_ID, "g");

            return new FoodRecord(externalId, new IngredientNutrition(name, calories, new Macros(protein, carbs, fat)));
        }
        catch (RuntimeException exception) {
            // Skip an invalid individual food record.
            return null;
        }
    }

    private static final class FoodRecord {
        final String id;
        final IngredientNutrition nutrition;

        FoodRecord(String id, IngredientNutrition nutrition) {
            this.id = id;
            this.nutrition = nutrition;
        }

        ExternalFoodSearchResult toSearchResult() {
            return new ExternalFoodSearchResult(id, nutrition.name, nutrition.calories,
                    nutrition.macros.protein, nutrition.macros.carbs, nutrition.macros.fat);
        }
    }

    /**
     * Finds a nutritional value using its FDC nutrient ID.
     *
     * <p>Checks both nutrientId and number because response
     * representations may use different identifier fields.</p>
     *
     * <p>Only finite, nonnegative values with the expected
     * measurement unit are accepted.</p>
     *
     * @param nutrients array of USDA nutrient objects
     * @param nutrientId desired nutrient identifier
     * @param expectedUnit expected nutrient unit
     * @return nutrient amount, or null if unavailable
     */
    private Double getNutrient(
            JsonArray nutrients,
            int nutrientId,
            String expectedUnit) {

        for (JsonElement element : nutrients) {

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject nutrient = element.getAsJsonObject();

            Integer id = getInteger(
                    nutrient, "nutrientId");

            if (id == null) {
                id = getInteger(nutrient, "number");
            }

            if (id == null || id != nutrientId) {
                continue;
            }

            String unit = getString(nutrient, "unitName");

            if (unit == null
                    || !expectedUnit.equalsIgnoreCase(unit)) {
                continue;
            }

            Double amount = getDouble(nutrient, "value");

            // Support response variants that use "amount".
            if (amount == null) {
                amount = getDouble(nutrient, "amount");
            }

            if (amount != null
                    && Double.isFinite(amount)
                    && amount >= 0) {

                return amount;
            }
        }

        return null;
    }

    /**
     * Reads a nonblank string from a JSON object.
     *
     * @param object JSON object
     * @param property property name
     * @return trimmed string, or null if unavailable
     */
    private String getString(
            JsonObject object,
            String property) {

        JsonElement element = object.get(property);

        if (element == null || element.isJsonNull()
                || !element.isJsonPrimitive()) {
            return null;
        }

        String value = element.getAsString().trim();

        return value.isEmpty() ? null : value;
    }

    /**
     * Reads an integer property from a JSON object.
     *
     * @param object JSON object
     * @param property property name
     * @return integer value, or null if unavailable
     */
    private Integer getInteger(
            JsonObject object,
            String property) {

        try {
            String value = getString(object, property);

            return value == null
                    ? null
                    : Integer.parseInt(value);
        }
        catch (NumberFormatException exception) {
            return null;
        }
    }

    /**
     * Reads a double property from a JSON object.
     *
     * @param object JSON object
     * @param property property name
     * @return numeric value, or null if unavailable
     */
    private Double getDouble(
            JsonObject object,
            String property) {

        try {
            String value = getString(object, property);

            return value == null
                    ? null
                    : Double.parseDouble(value);
        }
        catch (NumberFormatException exception) {
            return null;
        }
    }
}
