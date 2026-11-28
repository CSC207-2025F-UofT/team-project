package data_access;
import use_case.import_food.FoodDataGateway;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import entity.FoodItem;
import entity.NutritionTotals;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class UsdaFoodClient implements FoodDataGateway {
    private static final String BASE_URL = "https://api.nal.usda.gov/fdc/v1";
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private final String apiKey;

    public UsdaFoodClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Set USDA_API_KEY first.");
        }
        this.apiKey = apiKey;
    }

    @Override
    public Map<Integer, String> search(String query)
            throws IOException, InterruptedException {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Enter a food name.");
        }
        JsonObject response = get("/foods/search?query=" + encode(query.strip())
                + "&dataType=Foundation,SR%20Legacy&pageSize=15");

        Map<Integer, String> foods = new LinkedHashMap<>();
        for (JsonElement element : ApiJson.array(response, "foods")) {
            if (element.isJsonObject()) {
                JsonObject food = element.getAsJsonObject();
                Double id = ApiJson.number(food, "fdcId");
                String description = ApiJson.text(food, "description");
                if (id != null && id > 0 && !description.isEmpty()) {
                    foods.put(id.intValue(), description);
                }
            }
        }
        return foods;
    }

    @Override
    public FoodItem getFood(int fdcId) throws IOException, InterruptedException {
        JsonObject food = get("/food/" + fdcId + "?format=full");
        Map<Integer, Double> nutrients = new HashMap<>();

        for (JsonElement element : ApiJson.array(food, "foodNutrients")) {
            if (element.isJsonObject()) {
                JsonObject row = element.getAsJsonObject();
                Double amount = ApiJson.number(row, "amount");
                JsonObject nutrient = ApiJson.object(row, "nutrient");
                Double id = nutrient == null ? null : ApiJson.number(nutrient, "id");
                if (id != null && amount != null && amount >= 0) {
                    nutrients.put(id.intValue(), amount);
                }
            }
        }

        Double calories = nutrients.getOrDefault(1008,
                nutrients.getOrDefault(2048, nutrients.get(2047)));
        Double protein = nutrients.get(1003);
        Double carbs = nutrients.get(1005);
        Double fat = nutrients.get(1004);
        String description = ApiJson.text(food, "description");
        if (description.isEmpty() || calories == null || protein == null || carbs == null || fat == null) {
            throw new IOException("USDA nutrition data is incomplete for food " + fdcId);
        }

        return new FoodItem("usda-" + fdcId, description,
                new NutritionTotals(calories, protein, carbs, fat));
    }

    private JsonObject get(String pathAndQuery) throws IOException, InterruptedException {
        URI uri = URI.create(BASE_URL + pathAndQuery + "&api_key=" + encode(apiKey));
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("USDA request failed (HTTP " + response.statusCode() + ")");
        }
        return ApiJson.requireObject(ApiJson.parse(response.body(), "USDA"), "USDA");
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
