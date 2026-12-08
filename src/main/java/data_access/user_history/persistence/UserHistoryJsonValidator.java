package data_access.user_history.persistence;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Validates the JSON structure before conversion to persistence DTOs.
 *
 * Prevents Gson from silently converting incompatible field types.
 * Domain-level validation remains the responsibility of the mapper
 * and repository state.
 */
public final class UserHistoryJsonValidator {

    private static final int SCHEMA_VERSION = 1;

    /**
     * Creates a new user history json validator instance.
     */
    private UserHistoryJsonValidator() {
    }

    /**
     * Validates a complete user history JSON document.
     *
     * @param document JSON document to validate
     * @throws IOException if the document has an invalid structure
     */
    public static void validate(JsonElement document)
            throws IOException {

        JsonObject root = requireObject(
                document, "User history");

        JsonElement version = root.get("schemaVersion");

        if (!isNumber(version)
                || version.getAsBigDecimal().compareTo(
                BigDecimal.valueOf(SCHEMA_VERSION)) != 0) {

            throw new IOException(
                    "Unsupported user history schema version.");
        }

        for (JsonElement day : requireArray(root, "days")) {
            validateDay(requireObject(day, "History day"));
        }
    }

    /**
     * Validates the day structure.
     *
     * @param day the day
     * @throws IOException if the operation cannot be completed
     */
    private static void validateDay(JsonObject day)
            throws IOException {

        requireString(day, "date");

        JsonElement schedule = day.get("schedule");
        JsonElement plan = day.get("plan");
        JsonElement foodLog = day.get("foodLog");

        if (isPresent(schedule) != isPresent(plan)) {
            throw new IOException(
                    "Plan and schedule must exist together.");
        }

        if (isPresent(schedule)) {
            validateSchedule(
                    requireObject(schedule, "Schedule"));
        }

        if (isPresent(plan)) {
            validatePlan(
                    requireObject(plan, "Plan"));
        }

        if (isPresent(foodLog)) {
            validateFoodLog(
                    requireObject(foodLog, "Food log"));
        }
    }

    /**
     * Validates the schedule structure.
     *
     * @param schedule the meal schedule
     * @throws IOException if the operation cannot be completed
     */
    private static void validateSchedule(JsonObject schedule)
            throws IOException {

        for (JsonElement slot : requireArray(schedule, "slots")) {

            JsonObject slotObject = requireObject(
                    slot, "Meal slot");

            requireString(slotObject, "id");
            requireString(slotObject, "name");
        }
    }

    /**
     * Validates the plan structure.
     *
     * @param plan the daily meal plan
     * @throws IOException if the operation cannot be completed
     */
    private static void validatePlan(JsonObject plan)
            throws IOException {

        requireString(plan, "id");

        for (JsonElement meal :
                requireArray(plan, "plannedMeals")) {

            validateMeal(
                    requireObject(meal, "Planned meal"),
                    false);
        }
    }

    /**
     * Validates the food log structure.
     *
     * @param foodLog the food log
     * @throws IOException if the operation cannot be completed
     */
    private static void validateFoodLog(JsonObject foodLog)
            throws IOException {

        requireString(foodLog, "id");

        if (foodLog.has("actualSlots")) {

            for (JsonElement slot :
                    requireArray(foodLog, "actualSlots")) {

                JsonObject slotObject = requireObject(
                        slot, "Actual meal slot");

                requireString(slotObject, "id");
                requireString(slotObject, "name");
            }
        }

        for (JsonElement meal :
                requireArray(foodLog, "recordedMeals")) {

            validateMeal(
                    requireObject(meal, "Recorded meal"),
                    true);
        }
    }

    /**
     * Validates the meal structure.
     *
     * @param meal the meal
     * @param recorded the recorded
     * @throws IOException if the operation cannot be completed
     */
    private static void validateMeal(
            JsonObject meal, boolean recorded)
            throws IOException {

        requireString(meal, "id");
        requireString(meal, "mealSlotId");

        if (recorded) {
            requireString(meal, "consumedAt");
        }

        for (JsonElement portion :
                requireArray(meal, "portions")) {

            validatePortion(
                    requireObject(portion, "Food portion"));
        }
    }

    /**
     * Validates the portion structure.
     *
     * @param portion the portion
     * @throws IOException if the operation cannot be completed
     */
    private static void validatePortion(JsonObject portion)
            throws IOException {

        requireString(portion, "foodId");
        requireString(portion, "foodName");

        requireNumber(portion, "quantityGrams");
        JsonElement partialWeight = portion.get("partialWeight");
        if (partialWeight != null && !partialWeight.isJsonNull() && (!partialWeight.isJsonPrimitive()
                || !partialWeight.getAsJsonPrimitive().isBoolean())) {
            throw new IOException("Invalid partial weight flag.");
        }

        JsonObject nutrition = requireObject(
                portion.get("nutrition"), "Nutrition");

        requireNumber(nutrition, "calories");
        requireNumber(nutrition, "protein");
        requireNumber(nutrition, "carbs");
        requireNumber(nutrition, "fat");
        JsonElement missing = nutrition.get("missingNutrients");
        if (missing != null && !missing.isJsonNull()) {
            requireNumber(nutrition, "missingNutrients");
            double mask = missing.getAsDouble();
            if (mask < 0 || mask > 15 || mask != (int) mask) {
                throw new IOException("Invalid missing nutrient mask.");
            }
        }
    }

    private static JsonObject requireObject(
            JsonElement element, String name)
            throws IOException {

        if (element == null || !element.isJsonObject()) {
            throw new IOException(
                    "Expected a JSON object for " + name + ".");
        }

        return element.getAsJsonObject();
    }

    private static Iterable<JsonElement> requireArray(
            JsonObject object, String name)
            throws IOException {

        JsonElement element = object.get(name);

        if (element == null || !element.isJsonArray()) {
            throw new IOException(
                    "Expected a JSON array for " + name + ".");
        }

        return element.getAsJsonArray();
    }

    private static void requireString(
            JsonObject object, String name)
            throws IOException {

        JsonElement element = object.get(name);

        if (element == null
                || !element.isJsonPrimitive()
                || !element.getAsJsonPrimitive().isString()) {

            throw new IOException(
                    "Expected a string for " + name + ".");
        }
    }

    private static void requireNumber(
            JsonObject object, String name)
            throws IOException {

        JsonElement element = object.get(name);

        if (!isNumber(element)) {
            throw new IOException(
                    "Expected a number for " + name + ".");
        }

        if (!Double.isFinite(element.getAsDouble())) {
            throw new IOException(
                    "Expected a finite number for " + name + ".");
        }
    }

    /**
     * Checks whether a JSON element represents a number.
     *
     * @param element the element
     * @return whether the condition is satisfied
     */
    private static boolean isNumber(JsonElement element) {

        return element != null
                && element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isNumber();
    }

    /**
     * Checks whether a JSON element exists and is not null.
     *
     * @param element the element
     * @return whether the condition is satisfied
     */
    private static boolean isPresent(JsonElement element) {

        return element != null && !element.isJsonNull();
    }
}