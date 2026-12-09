package data_access.user_history.persistence;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import data_access.user_history.persistence.UserHistoryJsonStorage;
import data_access.user_history.persistence.UserHistoryJsonValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/** Tests validation of required fields and types in user history JSON. */
class UserHistoryJsonValidatorTest {

    @TempDir
    Path tempDir;

    private static final String VALID_JSON =
            "{"
                    + "\"schemaVersion\":1,"
                    + "\"days\":[{"
                    + "\"date\":\"2026-11-27\","
                    + "\"schedule\":{\"slots\":["
                    + "{\"id\":\"slot-001\",\"name\":\"Breakfast\"}"
                    + "]},"
                    + "\"plan\":{"
                    + "\"id\":\"plan-001\","
                    + "\"plannedMeals\":[{"
                    + "\"id\":\"meal-001\","
                    + "\"mealSlotId\":\"slot-001\","
                    + "\"portions\":[{"
                    + "\"foodId\":\"food-001\","
                    + "\"foodName\":\"Chicken Breast\","
                    + "\"quantityGrams\":200,"
                    + "\"nutrition\":{"
                    + "\"calories\":330,"
                    + "\"protein\":62,"
                    + "\"carbs\":0,"
                    + "\"fat\":7.2"
                    + "}"
                    + "}]"
                    + "}]"
                    + "},"
                    + "\"foodLog\":null"
                    + "}]"
                    + "}";

    /**
     * Verifies that validate.
     *
     * @param json the json
     * @throws IOException if the operation cannot be completed
     */
    private void validate(String json) throws IOException {

        JsonElement document = JsonParser.parseString(json);

        UserHistoryJsonValidator.validate(document);
    }

    /**
     * Verifies valid empty history is accepted.
     */
    @Test
    void testValidEmptyHistoryIsAccepted() {

        assertDoesNotThrow(() ->
                validate("{\"schemaVersion\":1,\"days\":[]}"));
    }

    /**
     * Verifies valid complete history is accepted.
     */
    @Test
    void testValidCompleteHistoryIsAccepted() {

        assertDoesNotThrow(() -> validate(VALID_JSON));
    }

    /**
     * Verifies string schema version is rejected.
     */
    @Test
    void testStringSchemaVersionIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"schemaVersion\":1",
                        "\"schemaVersion\":\"1\"")));
    }

    /**
     * Verifies fractional schema version is rejected.
     */
    @Test
    void testFractionalSchemaVersionIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"schemaVersion\":1",
                        "\"schemaVersion\":1.5")));
    }

    /**
     * Verifies root array is rejected.
     */
    @Test
    void testRootArrayIsRejected() {

        assertThrows(IOException.class, () ->
                validate("[]"));
    }

    /**
     * Verifies non array days is rejected.
     */
    @Test
    void testNonArrayDaysIsRejected() {

        assertThrows(IOException.class, () ->
                validate("{\"schemaVersion\":1,\"days\":{}}"));
    }

    /**
     * Verifies numeric date is rejected.
     */
    @Test
    void testNumericDateIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"date\":\"2026-11-27\"",
                        "\"date\":20261127")));
    }

    /**
     * Verifies numeric slot id is rejected.
     */
    @Test
    void testNumericSlotIdIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"id\":\"slot-001\"",
                        "\"id\":123")));
    }

    /**
     * Verifies boolean slot name is rejected.
     */
    @Test
    void testBooleanSlotNameIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"name\":\"Breakfast\"",
                        "\"name\":true")));
    }

    /**
     * Verifies string quantity is rejected.
     */
    @Test
    void testStringQuantityIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"quantityGrams\":200",
                        "\"quantityGrams\":\"200\"")));
    }

    /**
     * Verifies string calories are rejected.
     */
    @Test
    void testStringCaloriesAreRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"calories\":330",
                        "\"calories\":\"330\"")));
    }

    /**
     * Verifies boolean nutrition value is rejected.
     */
    @Test
    void testBooleanNutritionValueIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"protein\":62",
                        "\"protein\":true")));
    }

    /**
     * Verifies missing nutrition field is rejected.
     */
    @Test
    void testMissingNutritionFieldIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        ",\"fat\":7.2", "")));
    }

    /**
     * Verifies non finite nutrition value is rejected.
     */
    @Test
    void testNonFiniteNutritionValueIsRejected() {

        assertThrows(IOException.class, () ->
                validate(VALID_JSON.replace(
                        "\"calories\":330",
                        "\"calories\":1e400")));
    }

    /**
     * Verifies plan without schedule is rejected.
     */
    @Test
    void testPlanWithoutScheduleIsRejected() {

        String json = "{"
                + "\"schemaVersion\":1,"
                + "\"days\":[{"
                + "\"date\":\"2026-11-27\","
                + "\"plan\":{"
                + "\"id\":\"plan-001\","
                + "\"plannedMeals\":[]"
                + "}"
                + "}]"
                + "}";

        assertThrows(IOException.class, () ->
                validate(json));
    }

    /**
     * Verifies actual only log is accepted.
     */
    @Test
    void testActualOnlyLogIsAccepted() {

        String json = "{"
                + "\"schemaVersion\":1,"
                + "\"days\":[{"
                + "\"date\":\"2026-11-27\","
                + "\"schedule\":null,"
                + "\"plan\":null,"
                + "\"foodLog\":{"
                + "\"id\":\"log-001\","
                + "\"recordedMeals\":[]"
                + "}"
                + "}]"
                + "}";

        assertDoesNotThrow(() -> validate(json));
    }

    /**
     * Verifies storage rejects incorrect field types.
     *
     * @throws IOException if the operation cannot be completed
     */
    @Test
    void testStorageRejectsIncorrectFieldTypes()
            throws IOException {

        Path file = tempDir.resolve("user_history.json");

        String invalid = VALID_JSON.replace(
                "\"quantityGrams\":200",
                "\"quantityGrams\":\"200\"");

        Files.writeString(file, invalid);

        UserHistoryJsonStorage storage =
                new UserHistoryJsonStorage(file);

        assertThrows(IOException.class, storage::load);

        assertEquals(invalid, Files.readString(file));
    }
}
