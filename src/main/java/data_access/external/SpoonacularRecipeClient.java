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
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface.PortionDataAccess;
import use_case.meal_generator.generate_meal.recipe_search.RecipeSearchDataAccessInterface;

/** Uses Spoonacular to search recipes, load recipe details, and estimate portions. */
public final class SpoonacularRecipeClient
        implements RecipeSearchDataAccessInterface, PortionDataAccess {
    private final String apiKey;
    private final ResponseBody responseBody;

    @FunctionalInterface
    interface ResponseBody {
        String get(HttpRequest request) throws IOException, InterruptedException;
    }

    public SpoonacularRecipeClient(String apiKey) {
        this(apiKey, httpResponseBody());
    }

    SpoonacularRecipeClient(String apiKey, ResponseBody responseBody) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Spoonacular API key is required.");
        }
        this.apiKey = apiKey.strip();
        this.responseBody = responseBody;
    }

    @Override
    public String source() {
        return "Spoonacular";
    }

    @Override
    public List<Match> findRecipes(List<String> terms)
            throws IOException, InterruptedException {
        if (terms.isEmpty()) {
            return List.of();
        }
        String ingredients = URLEncoder.encode(String.join(",", terms), StandardCharsets.UTF_8);
        JsonArray results = ApiJson.requireArray(get("/recipes/findByIngredients?ingredients=" + ingredients
                + "&number=5&ranking=2&ignorePantry=false"), source());

        List<Match> matches = new ArrayList<>();
        for (JsonElement entry : results) {
            if (!entry.isJsonObject()) {
                continue;
            }
            JsonObject result = entry.getAsJsonObject();
            Double usedCount = ApiJson.number(result, "usedIngredientCount");
            String id = ApiJson.text(result, "id");
            String title = ApiJson.text(result, "title");
            if (id.isEmpty() || title.isEmpty() || usedCount != null && usedCount <= 0) {
                continue;
            }
            List<String> missingNames = new ArrayList<>();
            for (JsonElement missing : ApiJson.array(result, "missedIngredients")) {
                if (missing.isJsonObject()) {
                    String name = ApiJson.text(missing.getAsJsonObject(), "name");
                    if (!name.isEmpty()) {
                        missingNames.add(name);
                    }
                }
            }
            matches.add(new Match(id, title, usedCount == null ? 0 : usedCount.intValue(),
                    missingNames, List.of()));
        }
        return matches;
    }

    @Override
    public List<Ingredient> loadIngredients(Match match) throws IOException, InterruptedException {
        return loadRecipeDetails(match).ingredients;
    }

    @Override
    public RecipeDetails loadRecipeDetails(Match match) throws IOException, InterruptedException {
        JsonObject recipe = ApiJson.requireObject(
                get("/recipes/" + URLEncoder.encode(match.id, StandardCharsets.UTF_8)
                        + "/information?includeNutrition=true"), source());
        return new RecipeDetails(parseIngredients(recipe), cookingInstructions(recipe));
    }

    private static String cookingInstructions(JsonObject recipe) {
        List<String> steps = new ArrayList<>();
        for (JsonElement section : ApiJson.array(recipe, "analyzedInstructions")) {
            if (section.isJsonObject()) {
                for (JsonElement step : ApiJson.array(section.getAsJsonObject(), "steps")) {
                    if (step.isJsonObject()) {
                        String instruction = ApiJson.text(step.getAsJsonObject(), "step");
                        if (!instruction.isBlank()) {
                            steps.add((steps.size() + 1) + ". " + instruction);
                        }
                    }
                }
            }
        }
        return steps.isEmpty() ? ApiJson.text(recipe, "instructions") : String.join("\n", steps);
    }

    static List<Ingredient> parseIngredients(JsonObject recipe) {
        JsonArray details = ApiJson.array(recipe, "extendedIngredients");
        Double servings = ApiJson.number(recipe, "servings");
        JsonObject nutrition = ApiJson.object(recipe, "nutrition");
        Map<String, Double> caloriesById = new LinkedHashMap<>();
        Map<String, Macros> macrosById = new LinkedHashMap<>();
        if (nutrition != null && servings != null && servings > 0) {
            for (JsonElement entry : ApiJson.array(nutrition, "ingredients")) {
                if (entry.isJsonObject()) {
                    JsonObject item = entry.getAsJsonObject();
                    String id = ApiJson.text(item, "id");
                    if (!id.isEmpty()) {
                        Double calories = ApiJson.calories(item);
                        if (calories != null) {
                            caloriesById.merge(id, calories * servings, Double::sum);
                        }
                        macrosById.merge(id, macrosInGrams(item).scale(servings), Macros::plus);
                    }
                }
            }
        }

        Map<String, Integer> occurrences = new LinkedHashMap<>();
        for (JsonElement entry : details) {
            if (entry.isJsonObject()) {
                occurrences.merge(ApiJson.text(entry.getAsJsonObject(), "id"), 1, Integer::sum);
            }
        }
        List<Ingredient> ingredients = new ArrayList<>();
        for (JsonElement entry : details) {
            if (!entry.isJsonObject()) {
                continue;
            }
            JsonObject item = entry.getAsJsonObject();
            String id = ApiJson.text(item, "id");
            String name = ApiJson.text(item, "name");
            if (!name.isEmpty()) {
                boolean unique = occurrences.get(id) == 1;
                Double calories = unique ? caloriesById.get(id) : null;
                Macros macros = unique ? macrosById.getOrDefault(id, Macros.UNKNOWN) : Macros.UNKNOWN;
                String measure = ingredientMeasure(item);
                String original = ApiJson.text(item, "original");
                ingredients.add(new Ingredient(name, original.isBlank() ? measure : original, measure, calories, macros));
            }
        }
        return ingredients;
    }

    private static Macros macrosInGrams(JsonObject nutrition) {
        return new Macros(ApiJson.nutrientAmount(nutrition, "Protein", "g"),
                ApiJson.nutrientAmount(nutrition, "Carbohydrates", "g"),
                ApiJson.nutrientAmount(nutrition, "Fat", "g"));
    }

    private static String ingredientMeasure(JsonObject item) {
        JsonObject measures = ApiJson.object(item, "measures");
        JsonObject metric = measures == null ? null : ApiJson.object(measures, "metric");
        if (metric == null || ApiJson.text(metric, "amount").isEmpty()) {
            return ApiJson.text(item, "original");
        }
        String unit = ApiJson.text(metric, "unitLong");
        if (unit.isEmpty()) {
            unit = ApiJson.text(metric, "unitShort");
        }
        return (ApiJson.text(metric, "amount") + " " + unit).strip();
    }

    @Override
    public double toGrams(String name, double amount, String unit)
            throws IOException, InterruptedException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IOException("Invalid recipe amount for " + name + ".");
        }

        String sourceUnit = unit == null || unit.isBlank() ? "piece" : unit.strip();
        if ("g".equalsIgnoreCase(sourceUnit)
                || "gram".equalsIgnoreCase(sourceUnit)
                || "grams".equalsIgnoreCase(sourceUnit)) {
            return amount;
        }

        JsonObject converted = ApiJson.requireObject(get("/recipes/convert?ingredientName="
                + URLEncoder.encode(name, StandardCharsets.UTF_8)
                + "&sourceAmount=" + amount
                + "&sourceUnit=" + URLEncoder.encode(sourceUnit, StandardCharsets.UTF_8)
                + "&targetUnit=grams"), source());

        JsonElement target = converted.get("targetAmount");
        if (target == null || !target.isJsonPrimitive()
                || !target.getAsJsonPrimitive().isNumber()) {
            throw new IOException("Spoonacular returned no weight for " + name + ".");
        }

        double grams = target.getAsDouble();
        if (!Double.isFinite(grams) || grams <= 0) {
            throw new IOException("Spoonacular returned an invalid weight for " + name + ".");
        }
        return grams;
    }

    @Override
    public Map<String, Estimate> estimatePortions(List<String> ingredientLines)
            throws IOException, InterruptedException {
        String body = "ingredientList="
                + URLEncoder.encode(String.join("\n", ingredientLines), StandardCharsets.UTF_8)
                + "&servings=1&includeNutrition=true";

        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("https://api.spoonacular.com/recipes/parseIngredients"))
                .header("x-api-key", apiKey)
                .header("Content-Type", "application/x-www-form-urlencoded")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        Map<String, Estimate> estimates = new LinkedHashMap<>();
        JsonArray items = ApiJson.requireArray(ApiJson.parse(responseBody.get(request), source()), source());
        for (JsonElement entry : items) {
            if (!entry.isJsonObject()) {
                continue;
            }
            JsonObject item = entry.getAsJsonObject();
            JsonObject nutrition = ApiJson.object(item, "nutrition");
            JsonObject weight = nutrition == null ? null : ApiJson.object(nutrition, "weightPerServing");
            if (weight != null && "g".equalsIgnoreCase(ApiJson.text(weight, "unit"))) {
                Double grams = ApiJson.number(weight, "amount");
                if (grams != null && grams > 0) {
                    estimates.put(ApiJson.text(item, "original"),
                            new Estimate(grams, ApiJson.calories(nutrition), macrosInGrams(nutrition)));
                }
            }
        }
        return estimates;
    }

    private JsonElement get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("https://api.spoonacular.com" + path))
                .header("x-api-key", apiKey)
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        return ApiJson.parse(responseBody.get(request), source());
    }

    private static ResponseBody httpResponseBody() {
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        return request -> {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("Spoonacular returned HTTP " + response.statusCode());
            }
            return response.body();
        };
    }
}
