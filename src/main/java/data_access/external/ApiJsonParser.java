package data_access.external;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;

/** Parses provider responses and handles optional JSON fields. */
final class ApiJsonParser {
    private ApiJsonParser() {
    }

    static JsonElement parse(String body, String source) throws IOException {
        try {
            return JsonParser.parseString(body);
        } catch (JsonParseException exception) {
            throw new IOException(source + " returned invalid JSON.", exception);
        }
    }

    static JsonObject requireObject(JsonElement response, String source) throws IOException {
        if (!response.isJsonObject()) {
            throw new IOException(source + " returned an unexpected response.");
        }
        return response.getAsJsonObject();
    }

    static JsonArray requireArray(JsonElement response, String source) throws IOException {
        if (!response.isJsonArray()) {
            throw new IOException(source + " returned an unexpected response.");
        }
        return response.getAsJsonArray();
    }

    static JsonObject object(JsonObject parent, String key) {
        JsonElement field = parent.get(key);
        return field != null && field.isJsonObject() ? field.getAsJsonObject() : null;
    }

    static JsonArray array(JsonObject parent, String key) {
        JsonElement field = parent.get(key);
        return field != null && field.isJsonArray() ? field.getAsJsonArray() : new JsonArray();
    }

    static String text(JsonObject parent, String key) {
        JsonElement field = parent.get(key);
        return field != null && field.isJsonPrimitive() ? field.getAsString().strip() : "";
    }

    static Double number(JsonObject parent, String key) {
        JsonElement field = parent.get(key);
        if (field == null || !field.isJsonPrimitive() || !field.getAsJsonPrimitive().isNumber()) {
            return null;
        }
        double value = field.getAsDouble();
        return Double.isFinite(value) ? value : null;
    }

    static Double calories(JsonObject nutrition) {
        return nutrientAmount(nutrition, "Calories", null);
    }

    static Double nutrientAmount(JsonObject nutrition, String name, String unit) {
        for (JsonElement entry : array(nutrition, "nutrients")) {
            if (!entry.isJsonObject()) {
                continue;
            }
            JsonObject nutrient = entry.getAsJsonObject();
            if (name.equalsIgnoreCase(text(nutrient, "name"))
                    && (unit == null || unit.equalsIgnoreCase(text(nutrient, "unit")))) {
                Double amount = number(nutrient, "amount");
                if (amount != null && amount >= 0) {
                    return amount;
                }
            }
        }
        return null;
    }
}
